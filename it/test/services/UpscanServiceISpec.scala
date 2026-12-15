/*
 * Copyright 2026 HM Revenue & Customs
 *
 * Licensed under the Apache License, Version 2.0 (the "License");
 * you may not use this file except in compliance with the License.
 * You may obtain a copy of the License at
 *
 *     http://www.apache.org/licenses/LICENSE-2.0
 *
 * Unless required by applicable law or agreed to in writing, software
 * distributed under the License is distributed on an "AS IS" BASIS,
 * WITHOUT WARRANTIES OR CONDITIONS OF ANY KIND, either express or implied.
 * See the License for the specific language governing permissions and
 * limitations under the License.
 */

package services

import com.github.tomakehurst.wiremock.client.WireMock.*
import models.UserAnswers
import models.upload.*
import models.upscan.{FileUploadState, UploadJourney, UploadStatus}
import play.api.http.Status.OK
import services.UpscanService.State
import services.csvparser.UploadTemplateCsvSchema.{Column, TemplateError}
import support.ISpecBase
import uk.gov.hmrc.http.HeaderCarrier

import scala.io.Source
import scala.util.Using

import java.time.LocalDate

class UpscanServiceISpec extends ISpecBase {

  lazy val SUT: UpscanService = app.injector.instanceOf[UpscanService]
  given HeaderCarrier         = HeaderCarrier()
  // Based on the Welsh v20 workbook, with the supplied Welsh explanation header and populated dropdown values.
  private def welshCsv: String =
    Using.resource(Source.fromResource("templates/welsh-submission.csv", getClass.getClassLoader))(_.mkString)

  private def mockWelshCsvDownload(csv: String): Unit = {
    stubFor(
      get(urlEqualTo("/welsh.csv")).willReturn(
        aResponse()
          .withStatus(OK)
          .withHeader("Content-Type", "text/csv; charset=utf-8")
          .withBody(csv)
      )
    )
  }

  private def userAnswersWithUpload(journey: UploadJourney): UserAnswers =
    UserAnswers("welsh-upload")
      .set(
        journey.page,
        FileUploadState(
          "reference",
          UploadStatus.UploadedSuccessfully("welsh.csv", "text/csv", s"$wireMockBaseUrlAsString/welsh.csv", None)
        )
      )
      .get

  "UpscanService.fileUploadState with a Welsh CSV" must {
    for journey <- Seq(UploadJourney.Notification, UploadJourney.Certificate, UploadJourney.Combined) do {
      s"download and parse Welsh workbook values for $journey" in {
        mockWelshCsvDownload(welshCsv)

        val expected = Seq(
          CompanyStatus.Active,
          CompanyStatus.Administration,
          CompanyStatus.Dormant,
          CompanyStatus.Liquidation
        ).zipWithIndex.map { case (status, index) =>
          ParsedSubmissionRow(
            NotificationFields(
              s"Cwmni Cymru ${index + 1}",
              CompanyUtr("0123456789"),
              Some(CompanyCrn("12345678")),
              if index == 0 then CompanyType.PLC else CompanyType.LTD,
              status,
              LocalDate.of(2020, 12, 31)
            ),
            if journey == UploadJourney.Notification then None
            else
              Some(
                CertificateFields(
                  corporationTax = index == 0,
                  valueAddedTax = false,
                  paye = false,
                  insurancePremiumTax = false,
                  stampDutyLandTax = false,
                  stampDutyReserveTax = false,
                  petroleumRevenueTax = false,
                  customsDuties = false,
                  exciseDuties = false,
                  bankLevy = false,
                  certificateType = Some(if index == 0 then CertificateType.Qualified else CertificateType.Unqualified),
                  qualificationStatement = Option.when(index == 0)("Esboniad Cymraeg: trefniadau cyfrifyddu annigonol.")
                )
              )
          )
        }
        val result: State = SUT.fileUploadState(journey, userAnswersWithUpload(journey), Some("reference")).futureValue

        result mustBe State.Result("reference", expected)

        verify(1, getRequestedFor(urlEqualTo("/welsh.csv")))
      }
    }

    "reject an unknown status in a Welsh template" in {
      mockWelshCsvDownload(welshCsv.replace("Gweithredol", "Unknown"))

      val result: State = SUT
        .fileUploadState(UploadJourney.Combined, userAnswersWithUpload(UploadJourney.Combined), Some("reference"))
        .futureValue

      result mustBe
        State.ValidationFailed(
          Seq(TemplateParseError(14, Some(Column.CompanyStatus), TemplateError.CompanyStatusError))
        )

      verify(1, getRequestedFor(urlEqualTo("/welsh.csv")))
    }

    "reject an altered Welsh header" in {
      mockWelshCsvDownload(welshCsv.replace("Enw’r cwmni", "Wrong header"))

      val result: State = SUT
        .fileUploadState(UploadJourney.Combined, userAnswersWithUpload(UploadJourney.Combined), Some("reference"))
        .futureValue

      result mustBe
        State.ValidationFailed(Seq(TemplateParseError(13, None, TemplateError.InvalidTemplateError)))

      verify(1, getRequestedFor(urlEqualTo("/welsh.csv")))
    }
  }
}
