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

package models

import models.upload.*
import models.upload.CompanyStatus.{Active, Administration, Dormant, Liquidation}
import play.api.i18n.Messages
import models.upload.CompanyType.{LTD, PLC}

import java.time.LocalDate

final case class UnqualifiedCompany(
    name: String,
    utr: String,
    crn: Option[String],
    companyType: CompanyType,
    companyStatus: CompanyStatus,
    financialYearEndDate: LocalDate
)

extension (unqualifiedCompany : UnqualifiedCompany){

  def displayUnqualifiedType(using messages: Messages): String = {
    unqualifiedCompany.companyType match {
      case PLC => messages("certificateReviewQualified.type.PLC")
      case LTD => messages("certificateReviewQualified.type.LTD")
      case _ => unqualifiedCompany.companyType.toString
    }
  }

  def displayUnqualifiedStatus(using messages: Messages): String = {
    unqualifiedCompany.companyStatus match {
      case Active => messages("certificateReviewQualified.status.Active")
      case Administration => messages("certificateReviewQualified.status.Administration")
      case Dormant => messages("certificateReviewQualified.status.Dormant")
      case Liquidation => messages("certificateReviewQualified.status.Liquidation")
      case _ => unqualifiedCompany.companyStatus.toString
    }
  }
}
