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
import controllers.combined.submitCertificate.routes as submitCertificateRoutes
import models.pdf.PDFStatus.{EnglishOnly, NoLanguagesAvailable}
import org.jsoup.Jsoup
import org.jsoup.nodes.Document
import views.combined.submitCertificate.CombinedCertificateConfirmationViewSpec.*
import views.html.combined.submitCertificate.CombinedCertificateConfirmationView

class CombinedCertificateConfirmationViewSpec extends ViewSpecBase[CombinedCertificateConfirmationView] {

  private def generateView(displayLink: Boolean): Document = {
    val pdfStatus = if displayLink then EnglishOnly else NoLanguagesAvailable
    Jsoup.parse(SUT(certificateRef, pdfStatus).toString)
  }

  private val appConfig = app.injector.instanceOf[AppConfig]
  "CombinedCertificateConfirmationView" - {

    "when pdfStatus is EnglishOnly" - {
      val doc: Document = generateView(displayLink = true)

      doc.createTestsWithStandardPageElements(
        pageTitle = pageTitle,
        pageHeading = pageHeading,
        showBackLink = false,
        showIsThisPageNotWorkingProperlyLink = true,
        hasError = false
      )

      "with a confirmation panel that" - {
        "must have the correct title" - {
          doc.getConfirmationPanel.getPanelTitle.createTestWithText(text = panelTitle)
        }

        "must have the correct body" - {
          doc.getConfirmationPanel.getPanelBody.createTestWithText(text = panelBody)
        }

        "must have the reference number in bold" in {
          val strongTags = doc.getConfirmationPanel.getPanelBody.select("strong")
          strongTags.size() mustBe 1
          strongTags.get(0).text() mustBe certificateRef
        }
      }

      doc.createTestsWithParagraphs(
        pageParagraphs
      )

      doc.createTestsWithBulletPoints(
        pageListItemsWhenLinkDisplayed
      )

      doc.getMainContent
        .select("li span a")
        .get(0)
        .createTestWithLink(
          linkTestDescription = "page download",
          linkText = pageDownload,
          destinationUrl = pageDownloadUrl,
          isExternalLink = false
        )

      doc.getMainContent
        .select("li span a")
        .get(1)
        .createTestWithLink(
          linkTestDescription = "print this page",
          linkText = pagePrint,
          destinationUrl = "#",
          isExternalLink = false
        )

      doc
        .getElementById(pageAccountLinkId)
        .createTestWithLink(
          linkTestDescription = "page account",
          linkText = pageAccountPage,
          destinationUrl = appConfig.hubBaseUrl,
          isExternalLink = false
        )

      doc
        .getElementById(surveyLinkId)
        .createTestWithLink(
          linkTestDescription = "survey link",
          linkText = surveyLinkPage,
          destinationUrl = appConfig.surveyLink,
          isExternalLink = true
        )

      doc.createTestForInsetText(pageInsetText)
      doc.createTestsForSubheadings(pageSubheadings, includingError = true, tag = "h2")
      doc.createTestsWithOrWithoutError(hasError = false)
    }

    "when pdfStatus is NoLanguagesAvailable" - {
      val doc: Document = generateView(displayLink = false)

      doc.createTestsWithStandardPageElements(
        pageTitle = pageTitle,
        pageHeading = pageHeading,
        showBackLink = false,
        showIsThisPageNotWorkingProperlyLink = true,
        hasError = false
      )

      "with a confirmation panel that" - {
        "must have the correct title" - {
          doc.getConfirmationPanel.getPanelTitle.createTestWithText(text = panelTitle)
        }

        "must have the correct body" - {
          doc.getConfirmationPanel.getPanelBody.createTestWithText(text = panelBody)
        }

        "must have the reference number in bold" in {
          val strongTags = doc.getConfirmationPanel.getPanelBody.select("strong")
          strongTags.size() mustBe 1
          strongTags.get(0).text() mustBe certificateRef
        }
      }

      doc.createTestsWithParagraphs(
        pageParagraphs
      )

      doc.createTestsWithBulletPoints(
        pageListItemsWhenLinkNotDisplayed
      )

      doc.getMainContent
        .select("li span a")
        .get(0)
        .createTestWithLink(
          linkTestDescription = "print this page",
          linkText = pagePrint,
          destinationUrl = "#",
          isExternalLink = false
        )

      doc
        .getElementById(pageAccountLinkId)
        .createTestWithLink(
          linkTestDescription = "page account",
          linkText = pageAccountPage,
          destinationUrl = appConfig.hubBaseUrl,
          isExternalLink = false
        )

      doc
        .getElementById(surveyLinkId)
        .createTestWithLink(
          linkTestDescription = "survey link",
          linkText = surveyLinkPage,
          destinationUrl = appConfig.surveyLink,
          isExternalLink = true
        )
      doc.createTestsForSubheadings(pageSubheadings, includingError = true, tag = "h2")
      doc.createTestsWithOrWithoutError(hasError = false)
      doc.createTestsWithSubmissionButton(
        submitCertificateRoutes.CombinedCertificateConfirmationController.onSubmit(),
        continueText
      )
    }
  }
}

object CombinedCertificateConfirmationViewSpec {
  val pageHeading       = "Certificate submitted"
  val pageTitle: String = "Certificate submitted - Submit a notification and certificate"

  val certificateRef          = "SAOCRT0123456789"
  val pageDownloadUrl: String =
    s"/senior-accounting-officer/submission/certificate/download?certificateReference=$certificateRef&isWelsh=false"
  val panelTitle        = "Certificate submitted"
  val panelBody: String = s"Your reference number $certificateRef"

  val pageParagraphs: Seq[String] = Seq(
    "HMRC has received your certificate. We’ve sent a confirmation email to all the contacts you provided during registration.",
    "To keep a record of your submission, you can:",
    "Someone from HMRC may contact you if they need more information.",
    "You can submit a notification or another certificate from your account homepage.",
    "As a private beta user, you are using the first version of this service. Your feedback will help us improve it for future users.",
    "Take a short survey to tell us about your experience."
  )
  val pageListItemsWhenLinkDisplayed: Seq[String] = Seq(
    "download a PDF (English) to save a copy of all the answers. You may not be able to do this after you leave this page",
    "print this page to keep a paper copy of your confirmation"
  )

  val pageInsetText =
    "If you later realise the information is incorrect, contact your Customer Compliance Manager (CCM) if you have one, or email wmbc.saomailbox@hmrc.gov.uk for support."

  val pageListItemsWhenLinkNotDisplayed: Seq[String] = Seq(
    "print this page to keep a paper copy of your confirmation"
  )
  val pageDownload                 = "download a PDF (English)"
  val pagePrint                    = "print this page"
  val pageAccountPage              = "account homepage"
  val pageAccountLinkId            = "account-homepage-link"
  val surveyLinkPage               = "Take a short survey"
  val surveyLinkId                 = "survey-link"
  val pageSubheadings: Seq[String] = Seq("What happens next", "Before you go")
  val continueText                 = "Continue"
}
