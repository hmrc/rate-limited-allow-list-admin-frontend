import play.sbt.PlayImport.PlayKeys
import play.sbt.routes.RoutesKeys
import uk.gov.hmrc.DefaultBuildSettings

ThisBuild / majorVersion := 0
ThisBuild / scalaVersion := "3.3.7"
ThisBuild / scalacOptions += "-Wconf:msg=Flag.*repeatedly:s"

lazy val microservice = Project("rate-limited-allow-list-admin-frontend", file("."))
  .enablePlugins(play.sbt.PlayScala, SbtDistributablesPlugin)
  .disablePlugins(JUnitXmlReportPlugin) //Required to prevent https://github.com/scalatest/scalatest/issues/1427
  .settings(PlayKeys.playDefaultPort := 11309)
  .settings(
    TwirlKeys.templateImports ++= Seq(
      "play.api.mvc.Request",
      "play.twirl.api.HtmlFormat",
      "play.twirl.api.HtmlFormat._",
      "uk.gov.hmrc.govukfrontend.views.html.components._",
      "uk.gov.hmrc.hmrcfrontend.views.html.components._",
      "uk.gov.hmrc.hmrcfrontend.views.html.helpers._",
      "uk.gov.hmrc.hmrcfrontend.views.config._",
      "uk.gov.hmrc.govukfrontend.views.html.components.implicits._",
      "uk.gov.hmrc.hmrcfrontend.views.html.components.implicits._",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.controllers.actions.UserRequest",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.controllers.routes",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.views.helpers.{given, *}",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.models.*",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.viewmodels.*",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.viewmodels.helpers.*",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.viewmodels.helpers.given",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.viewmodels.helpers.all.*",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.viewmodels.govuk.styles.*"
    ),
    RoutesKeys.routesImport ++= Seq(
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.models.*",
      "uk.gov.hmrc.ratelimitedallowlistadminfrontend.controllers.actions.*"
    )
  )
  .settings(
    libraryDependencies ++= AppDependencies.compile ++ AppDependencies.test,
    // https://www.scala-lang.org/2021/01/12/configuring-and-suppressing-warnings.html
    // suppress warnings in generated routes files
    scalacOptions += "-Wconf:src=routes/.*:s",
    scalacOptions += "-Wconf:msg=unused import&src=html/.*:s",
    pipelineStages := Seq(gzip),
  )
  .settings(CodeCoverageSettings.settings)

lazy val it = project
  .enablePlugins(PlayScala)
  .dependsOn(microservice % "test->test")
  .settings(DefaultBuildSettings.itSettings())
  .settings(libraryDependencies ++= AppDependencies.it)
