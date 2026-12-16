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

import base.SpecBase
import services.csvparser.UploadTemplateCsvSchema.*
import services.csvparser.UploadTemplateStructureValidator

class UploadTemplateStructureValidatorSpec extends SpecBase {

  private val validator = new UploadTemplateStructureValidator()

  "validateSectionRow" - {

    "must accept English and Welsh section labels" in {
      Seq(("Notification", "Certificate"), ("Hysbysiad", "Tystysgrif")).foreach { case (notification, certificate) =>
        validator.validateSectionRow(Some(Vector("", notification, "", "", "", "", certificate))) mustBe empty
      }
    }

    "must return a missing_section_row error when no section row exists" in {
      val errors = validator.validateSectionRow(None)

      errors mustBe Seq(
        models.upload.TemplateParseError(
          line = SectionLineNumber,
          column = None,
          error = TemplateError.InvalidTemplateError
        )
      )
    }

    "must return both invalid_section_row errors when both section cells are wrong" in {
      val row    = Vector("", "wrong", "", "", "", "", "also-wrong")
      val errors = validator.validateSectionRow(Some(row))

      errors.map(_.error) mustBe Seq(TemplateError.InvalidTemplateError, TemplateError.InvalidTemplateError)
      errors.map(_.line).distinct mustBe Seq(SectionLineNumber)
    }
  }

  "validateHeaderRow" - {

    "must accept English, Welsh and mixed headers with normalized line endings" in {
      val rows = Seq(
        ExpectedHeaders.map(_._1),
        ExpectedHeaders.map(_._2),
        ExpectedHeaders.zipWithIndex.map { case ((english, welsh), index) =>
          if index % 2 == 0 then english else welsh
        }
      )
      for row <- rows; ending <- Seq("\n", "\r\n", "\r") do {
        validator.validateHeaderRow(
          Some(row.map(value => " " + value.replace("\n", ending) + " ").toVector)
        ) mustBe empty
      }
    }

    "must reject missing, incorrect and reordered headers and allow blank trailing columns" in {
      val headers = ExpectedHeaders.map(_._2).toVector
      Seq(headers.dropRight(1), headers.updated(0, "wrong"), headers.updated(0, headers(1))).foreach { row =>
        validator.validateHeaderRow(Some(row)).map(_.error) mustBe Seq(TemplateError.InvalidTemplateError)
      }
      validator.validateHeaderRow(Some(headers ++ Vector("", " "))) mustBe empty
    }

    "must return a missing_header_row error when no header row exists" in {
      val errors = validator.validateHeaderRow(None)

      errors mustBe Seq(
        models.upload.TemplateParseError(
          line = HeaderLineNumber,
          column = None,
          error = TemplateError.InvalidTemplateError
        )
      )
    }

    "must return unexpected_header_columns when non-empty extra columns are present" in {
      val headerWithExtra = ExpectedHeaders.map(_._1).toVector :+ "extra-header"

      val errors = validator.validateHeaderRow(Some(headerWithExtra))

      errors.exists(_.error == TemplateError.InvalidTemplateError) mustBe true
      errors.map(_.line).distinct mustBe Seq(HeaderLineNumber)
    }
  }
}
