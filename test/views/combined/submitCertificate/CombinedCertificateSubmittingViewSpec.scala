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
import config.AppConfig
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import views.combined.submitCertificate.CombinedCertificateSubmittingViewSpec.{panelHeading, panelTitle, waitText}
import views.html.combined.submitCertificate.CombinedCertificateSubmittingView

class CombinedCertificateSubmittingViewSpec extends ViewSpecBase[CombinedCertificateSubmittingView] {

  "CombinedCertificateSubmittingView" - {
    "must generate a view" - {
      AppConfig.setValue("senior-accounting-officer-hub-frontend.host", "hub-url")

      val doc: Document = Jsoup.parse(SUT().toString)

      doc.createTestsWithStandardPageElements(
        pageTitle = panelTitle,
        pageHeading = panelHeading,
        showBackLink = true,
        showIsThisPageNotWorkingProperlyLink = true,
        hasError = false
      )

      "must have a paragraph telling the user that it may take a few minutes" - {
        doc.getMainContent
          .select("#wait-text")
          .get(0)
          .createTestWithText(waitText)
      }

      doc.createTestForSpinner()
    }
  }
}

object CombinedCertificateSubmittingViewSpec {
  val panelTitle: String   = "Submitting your certificate - Submit a notification and certificate"
  val panelHeading: String = "Submitting your certificate"
  val waitText: String     = "This may take a few minutes - do not close or refresh the page."
}
