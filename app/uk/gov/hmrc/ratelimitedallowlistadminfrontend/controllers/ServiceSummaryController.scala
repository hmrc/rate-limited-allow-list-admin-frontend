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

package uk.gov.hmrc.ratelimitedallowlistadminfrontend.controllers

import play.api.Logging
import play.api.i18n.I18nSupport
import play.api.mvc.{Action, AnyContent, MessagesControllerComponents, Request}
import uk.gov.hmrc.play.bootstrap.frontend.controller.FrontendController
import uk.gov.hmrc.ratelimitedallowlistadminfrontend.connectors.RateLimitedAllowListConnector
import uk.gov.hmrc.ratelimitedallowlistadminfrontend.controllers.actions.AuthActions
import uk.gov.hmrc.ratelimitedallowlistadminfrontend.models.UserMode
import uk.gov.hmrc.ratelimitedallowlistadminfrontend.viewmodels.ServiceSummaryViewModel
import uk.gov.hmrc.ratelimitedallowlistadminfrontend.views.html.ServiceSummaryView

import javax.inject.{Inject, Singleton}
import scala.concurrent.ExecutionContext

@Singleton
class ServiceSummaryController @Inject()(
                                          mcc: MessagesControllerComponents,
                                          auth: AuthActions,
                                          connector: RateLimitedAllowListConnector,
                                          view: ServiceSummaryView
                                        )(using ExecutionContext) extends FrontendController(mcc), I18nSupport, Logging:
 
  def onPageLoad(service: String, mode: UserMode): Action[AnyContent] = {
    val authCheck = if mode.isAdmin then auth.authorized.service(service) else auth.authenticated()
    authCheck.async {
      request =>
        given Request[?] = request
        for
          summaries <- connector.getAllowLists(service)
        yield
          val vm = ServiceSummaryViewModel(summaries)
          if summaries.nonEmpty then Ok(view(service, vm, mode))
          else NotFound(view(service, vm, mode))
    }
  }
