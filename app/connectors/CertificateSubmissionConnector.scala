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

package connectors

import config.AppConfig
import models.certificate.{
  CertificateFaultToleranceResponse,
  CertificateSubmissionRequest,
  CertificateSubmissionResponse
}
import play.api.http.Status.{ACCEPTED, CREATED}
import play.api.libs.json.{JsSuccess, Json}
import play.api.libs.ws.writeableOf_JsValue
import uk.gov.hmrc.http.*
import uk.gov.hmrc.http.HttpReads.Implicits.readRaw
import uk.gov.hmrc.http.client.HttpClientV2

import scala.concurrent.{ExecutionContext, Future}

import java.util.UUID
import javax.inject.Inject

class CertificateSubmissionConnector @Inject() (
    httpClient: HttpClientV2,
    appConfig: AppConfig
)(using ExecutionContext) {

  def submit(request: CertificateSubmissionRequest)(using
      HeaderCarrier
  ): Future[CertificateSubmissionResponse] =
    httpClient
      .post(url"${appConfig.protectedServiceUrl}/senior-accounting-officer/certificate")
      .withBody(Json.toJson(request))
      .setHeader("correlationId" -> UUID.randomUUID().toString)
      .execute[HttpResponse]
      .map {
        case response if response.status == CREATED =>
          response.json.validate[CertificateSubmissionResponse] match {
            case JsSuccess(value, _) => value
            case _                   =>
              throw UpstreamErrorResponse(
                "Certificate submission response did not contain a valid certificateRef",
                CREATED
              )
          }
        case response =>
          throw UpstreamErrorResponse(response.body, response.status)
      }

  def submitWithFaultTolerance(
      request: CertificateSubmissionRequest,
      languageCode: String
  )(using HeaderCarrier): Future[CertificateFaultToleranceResponse] =
    httpClient
      .post(url"${appConfig.protectedServiceUrl}/senior-accounting-officer/v2/certificate")
      .withBody(Json.toJson(request))
      .setHeader("correlationId" -> UUID.randomUUID().toString)
      .setHeader("Accept-Language" -> languageCode)
      .execute[HttpResponse]
      .map {
        case response if response.status == ACCEPTED =>
          response.json.validate[CertificateFaultToleranceResponse] match {
            case JsSuccess(value, _) => value
            case _                   =>
              throw UpstreamErrorResponse(
                "Certificate submission response did not contain a valid idempotencyKey",
                ACCEPTED
              )
          }
        case response =>
          throw UpstreamErrorResponse(response.body, response.status)
      }

  def getStateOfWorkItem(idempotencyKey: String)(using HeaderCarrier): Future[HttpResponse] =
    httpClient
      .get(url"${appConfig.protectedServiceUrl}/senior-accounting-officer/v2/certificate/$idempotencyKey")
      .setHeader("correlationId" -> UUID.randomUUID().toString)
      .execute[HttpResponse]
}
