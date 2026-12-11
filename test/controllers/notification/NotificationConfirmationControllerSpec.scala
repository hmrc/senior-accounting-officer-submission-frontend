/*
 * Copyright 2025 HM Revenue & Customs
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

package controllers.notification

import base.SpecBase
import controllers.notification.routes as notificationRoutes
import controllers.routes
import models.JourneySection
import models.pdf.PDFStatus.{EnglishAndWelsh, NoLanguagesAvailable}
import org.mockito.ArgumentMatchers.any
import org.mockito.Mockito.when
import org.scalatestplus.mockito.MockitoSugar.mock
import play.api.inject.bind
import play.api.mvc.Call
import play.api.test.FakeRequest
import play.api.test.Helpers.*
import services.PDFAccessService
import views.html.notification.NotificationConfirmationView

import scala.concurrent.Future

class NotificationConfirmationControllerSpec extends SpecBase {

  def onwardRoute: Call = Call("GET", "/foo")

  def hardCodedNotRef: String = "SAONOT0123456789"

  "NotificationConfirmation Controller" - {

    "onPageLoad" - {
      "must return OK and a view with no link displayed when pdf is not available" in {

        val mockPDFAccessService = mock[PDFAccessService]
        when(
          mockPDFAccessService.checkPDFStatus(any(), any(), any(), any())(using any())
        )
          .thenReturn(Future.successful(NoLanguagesAvailable))

        val application = applicationBuilder(userAnswers = Some(completedNotificationReviewAnswers))
          .overrides(bind[PDFAccessService].toInstance(mockPDFAccessService))
          .build()

        running(application) {
          val request =
            FakeRequest(GET, notificationRoutes.NotificationConfirmationController.onPageLoad(hardCodedNotRef).url)

          val result = route(application, request).value

          val view = application.injector.instanceOf[NotificationConfirmationView]

          status(result) mustEqual OK
          contentAsString(result) mustEqual view(hardCodedNotRef, NoLanguagesAvailable)(using
            request,
            messages(application)
          ).toString
        }
      }

      "must return OK and a view with a link displayed when pdf is available" in {

        val mockPDFAccessService = mock[PDFAccessService]
        when(
          mockPDFAccessService.checkPDFStatus(any(), any(), any(), any())(using any())
        )
          .thenReturn(Future.successful(EnglishAndWelsh))

        val application = applicationBuilder(userAnswers = Some(completedNotificationReviewAnswers))
          .overrides(bind[PDFAccessService].toInstance(mockPDFAccessService))
          .build()

        running(application) {
          val request =
            FakeRequest(GET, notificationRoutes.NotificationConfirmationController.onPageLoad(hardCodedNotRef).url)

          val result = route(application, request).value

          val view = application.injector.instanceOf[NotificationConfirmationView]

          status(result) mustEqual OK
          contentAsString(result) mustEqual view(hardCodedNotRef, EnglishAndWelsh)(using
            request,
            messages(application)
          ).toString
        }
      }

      "must redirect to Journey Recovery for a GET if no existing data is found" in {

        val application = applicationBuilder(userAnswers = None).build()

        running(application) {
          val request =
            FakeRequest(GET, notificationRoutes.NotificationConfirmationController.onPageLoad(hardCodedNotRef).url)

          val result = route(application, request).value

          status(result) mustEqual SEE_OTHER
          redirectLocation(result).value mustEqual routes.JourneyRecoveryController
            .onPageLoad(section = Some(JourneySection.Notification))
            .url
        }
      }
    }
  }
}
