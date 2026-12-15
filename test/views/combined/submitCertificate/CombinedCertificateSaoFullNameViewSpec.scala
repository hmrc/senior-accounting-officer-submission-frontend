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

package views.combined.submitCertificate

import base.ViewSpecBase
import forms.certificate.CertificateSaoFullNameFormProvider
import models.Mode
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import play.api.data.Form
import views.combined.submitCertificate.CombinedCertificateSaoFullNameViewSpec.*
import views.html.combined.submitCertificate.CombinedCertificateSaoFullNameView

class CombinedCertificateSaoFullNameViewSpec extends ViewSpecBase[CombinedCertificateSaoFullNameView] {

  private val formProvider       = app.injector.instanceOf[CertificateSaoFullNameFormProvider]
  private val form: Form[String] = formProvider()

  private def generateView(form: Form[String], mode: Mode): Document = {
    val view = SUT(form, mode)
    Jsoup.parse(view.toString)
  }

  "CombinedCertificateSaoFullNameView" - {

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

          doc.createTestsWithASingleTextInput(
            name = "value",
            label = pageHeading,
            value = "",
            hint = None,
            hasError = false
          )

          doc.createTestsWithCaption(pageCaption)

          doc.createTestsWithSubmissionButton(
            action =
              controllers.combined.submitCertificate.routes.CombinedCertificateSaoFullNameController.onSubmit(mode),
            buttonText = "Continue"
          )

          doc.createTestsWithOrWithoutError(
            hasError = false
          )

          doc.createTestsForInputWidth()

        }

        "when the form is filled in" - {
          val doc = generateView(form.bind(Map("value" -> testInputValue)), mode)

          doc.createTestsWithStandardPageElements(
            pageTitle = pageTitle,
            pageHeading = pageHeading,
            showBackLink = true,
            showIsThisPageNotWorkingProperlyLink = true,
            hasError = false
          )

          doc.createTestsWithASingleTextInput(
            name = "value",
            label = pageHeading,
            value = testInputValue,
            hint = None,
            hasError = false
          )

          doc.createTestsWithCaption(pageCaption)

          doc.createTestsWithSubmissionButton(
            action =
              controllers.combined.submitCertificate.routes.CombinedCertificateSaoFullNameController.onSubmit(mode),
            buttonText = "Continue"
          )

          doc.createTestsWithOrWithoutError(
            hasError = false
          )

          doc.createTestsForInputWidth()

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

          doc.createTestsWithASingleTextInput(
            name = "value",
            label = pageHeading,
            value = "",
            hint = None,
            hasError = true
          )

          doc.createTestsWithCaption(pageCaption)

          doc.createTestsWithSubmissionButton(
            action =
              controllers.combined.submitCertificate.routes.CombinedCertificateSaoFullNameController.onSubmit(mode),
            buttonText = "Continue"
          )

          doc.createTestsWithOrWithoutError(
            hasError = true
          )

          doc.createTestsForInputWidth()
        }
      }
    }
  }
}

object CombinedCertificateSaoFullNameViewSpec {
  val pageHeading       = "What is the name of the SAO responsible for the certificate?"
  val pageCaption       = "Submit a certificate"
  val pageTitle: String =
    "What is the name of the SAO responsible for the certificate? - Submit a notification and certificate"
  val testInputValue = "myTestInputValue"
}
