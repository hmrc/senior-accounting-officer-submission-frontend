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

package views.combined.provideSaoDetails

import base.ViewSpecBase
import base.ViewSpecBase.DateFieldValues
import controllers.combined.provideSaoDetails.routes as provideSaoDetailsRoutes
import forms.notification.NotificationMultiSaoPreviousOfficerEndDateFormProvider
import models.Mode
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import play.api.data.Form
import views.combined.provideSaoDetails.CombinedMultiSaoPreviousOfficerEndDateViewSpec.*
import views.html.combined.provideSaoDetails.CombinedMultiSaoPreviousOfficerEndDateView

import java.time.LocalDate

class CombinedMultiSaoPreviousOfficerEndDateViewSpec extends ViewSpecBase[CombinedMultiSaoPreviousOfficerEndDateView] {

  private val formProvider          = app.injector.instanceOf[NotificationMultiSaoPreviousOfficerEndDateFormProvider]
  private val form: Form[LocalDate] = formProvider(saoName, saoStartDate)

  private def generateView(form: Form[LocalDate], mode: Mode): Document = {
    val view = SUT(saoName, form, mode, saoIndex)
    Jsoup.parse(view.toString)
  }

  "CombinedMultiSaoPreviousOfficerEndDateView" - {

    Mode.values.foreach { mode =>
      s"when using $mode" - {
        "when the form is not filled in" - {
          val doc = generateView(form, mode)

          doc.createTestsWithStandardPageElements(
            pageTitle = pageTitle,
            pageHeading = pageHeading,
            showBackLink = true,
            showIsThisPageNotWorkingProperlyLink = true,
            hasError = false
          )

          doc.createTestsWithDateInput(
            values = DateFieldValues("", "", ""),
            hasError = false
          )

          doc.createTestsWithSubmissionButton(
            action = provideSaoDetailsRoutes.CombinedMultiSaoPreviousOfficerEndDateController.onSubmit(mode, saoIndex),
            buttonText = "Continue"
          )

          doc.createTestsWithOrWithoutError(hasError = false)

          doc.createTestsWithCaption(pageCaption)

          doc.createTestMustShowHint(pageHint)
        }

        "when the form is filled in" - {
          val doc = generateView(form.bind(Map("value.day" -> "1", "value.month" -> "1", "value.year" -> "2000")), mode)

          doc.createTestsWithStandardPageElements(
            pageTitle = pageTitle,
            pageHeading = pageHeading,
            showBackLink = true,
            showIsThisPageNotWorkingProperlyLink = true,
            hasError = false
          )

          doc.createTestsWithDateInput(
            values = DateFieldValues("1", "1", "2000"),
            hasError = false
          )

          doc.createTestsWithSubmissionButton(
            action = provideSaoDetailsRoutes.CombinedMultiSaoPreviousOfficerEndDateController.onSubmit(mode, saoIndex),
            buttonText = "Continue"
          )

          doc.createTestsWithOrWithoutError(hasError = false)

          doc.createTestsWithCaption(pageCaption)

          doc.createTestMustShowHint(pageHint)
        }

        "when the form has errors" - {
          val doc = generateView(form.withError("value", "broken"), mode)

          doc.createTestsWithStandardPageElements(
            pageTitle = pageTitle,
            pageHeading = pageHeading,
            showBackLink = true,
            showIsThisPageNotWorkingProperlyLink = true,
            hasError = true
          )

          doc.createTestsWithDateInput(
            values = DateFieldValues("", "", ""),
            hasError = true
          )

          doc.createTestsWithSubmissionButton(
            action = provideSaoDetailsRoutes.CombinedMultiSaoPreviousOfficerEndDateController.onSubmit(mode, saoIndex),
            buttonText = "Continue"
          )

          doc.createTestsWithOrWithoutError(hasError = true)

          doc.createTestsWithCaption(pageCaption)

          doc.createTestMustShowHint(pageHint)
        }
      }
    }
  }
}

object CombinedMultiSaoPreviousOfficerEndDateViewSpec {
  val pageHeading             = "When did Firstname Lastname stop being the SAO?"
  val pageTitle               = "When did the previous SAO stop being the SAO? - Submit a notification and certificate"
  val saoIndex                = 3
  val saoName                 = "Firstname Lastname"
  val saoStartDate: LocalDate = LocalDate.of(1999, 1, 1)
  val pageCaption             = "Provide the SAO’s details"
  val pageHint                = "For example 01 6 2024"
}
