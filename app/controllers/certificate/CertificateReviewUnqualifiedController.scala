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

package controllers.certificate

import controllers.actions.*
import controllers.routes
import controllers.certificate.routes as certificateRoutes
import models.upload.*
import models.{CompanyPagination, JourneySection, NormalMode}
import navigation.CertificateNavigator
import pages.certificate.{CertificateReviewQualifiedPage, CertificateReviewUnqualifiedPage, CertificateSaoFullNamePage, CertificateUploadTemplateTablePage}
import play.api.i18n.{I18nSupport, MessagesApi}
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents}
import repositories.SessionRepository
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendBaseController
import views.html.certificate.CertificateReviewUnqualifiedView

import scala.concurrent.{ExecutionContext, Future}
import javax.inject.Inject

class CertificateReviewUnqualifiedController @Inject() (
    override val messagesApi: MessagesApi,
    identify: IdentifierAction,
    getData: DataRetrievalAction,
    requireData: DataRequiredAction,
    requireUploadSubmissionTemplateStageUnlocked: RequireCertificateUploadSubmissionTemplateUnlockedAction,
    val controllerComponents: MessagesControllerComponents,
    view: CertificateReviewUnqualifiedView,
    navigator: CertificateNavigator,
    sessionRepository: SessionRepository
)(implicit ec: ExecutionContext)
    extends FrontendBaseController
    with I18nSupport {

  def onPageLoad(page: Int = 0): Action[AnyContent] =
    (identify andThen getData andThen requireData andThen requireUploadSubmissionTemplateStageUnlocked) {
      implicit request =>
        val userAnswers = request.userAnswers
        (for {
          saoName        <- userAnswers.get(CertificateSaoFullNamePage)
          parsedTemplate <- userAnswers.get(CertificateUploadTemplateTablePage)
          totalCompanies       = parsedTemplate.rows.size
          unqualifiedCompanies = parsedTemplate.rows.flatMap(_.toUnqualifiedCompany)
        } yield {
          val allUnqualifiedCompanies = unqualifiedCompanies
          val paginatedData = CompanyPagination(items = allUnqualifiedCompanies, requestedPage = page, pageSize = 10)
          Ok(
            view(
              saoName = saoName,
              unqualifiedCompanies = paginatedData.items,
              companyCount = totalCompanies,
              totalUnqualifiedCompanies = allUnqualifiedCompanies.size,
              currentPage = paginatedData.currentPage,
              pageCount = paginatedData.pageCount
            )
          )
        }).fold(
          Redirect(routes.JourneyRecoveryController.onPageLoad(section = Some(JourneySection.Certificate)))
        )(identity)
    }

  def onSubmit(): Action[AnyContent] =
    (identify andThen getData andThen requireData andThen requireUploadSubmissionTemplateStageUnlocked).async {
      implicit request =>
        request.userAnswers
          .get(CertificateUploadTemplateTablePage)
          .fold(
            Future
              .successful(
                Redirect(
                  routes.JourneyRecoveryController.onPageLoad(section = Some(JourneySection.Certificate))
                )
              )
          ) {
            case tableData if tableData.hasErrors =>
              Future.successful(Redirect(certificateRoutes.CertificateUploadFormController.onPageLoad()))
            case tableData =>
              val hasNoQualifiedCompanies = tableData.rows.forall(_.toQualifiedCompany.isEmpty)
              for {
                updatedAnswers <- Future.fromTry(request.userAnswers.set(CertificateReviewUnqualifiedPage, true))
                finalAnswers <-
                  if (hasNoQualifiedCompanies)
                    Future.fromTry(updatedAnswers.set(CertificateReviewQualifiedPage, true))
                  else
                    Future.successful(updatedAnswers)
                _ <- sessionRepository.set(finalAnswers)
              } yield Redirect(navigator.nextPage(CertificateReviewUnqualifiedPage, NormalMode, finalAnswers))
          }
    }
}
