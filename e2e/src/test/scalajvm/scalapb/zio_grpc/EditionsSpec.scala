package scalapb.zio_grpc

import io.grpc.inprocess.{InProcessChannelBuilder, InProcessServerBuilder}
import scalapb.zio_grpc.echo_2026.{EchoRequest2026, EchoResponse2026, ZioEcho2026}
import zio._
import zio.test._

object EditionsSpec extends ZIOSpecDefault {
  def spec = test("round trips an explicitly present empty string using Edition 2026") {
    val name    = InProcessServerBuilder.generateName()
    val service = new ZioEcho2026.Echo2026 {
      def echo(request: EchoRequest2026) = ZIO.succeed(EchoResponse2026(value = request.value))
    }

    ZIO.scoped {
      val server  = ServerLayer.fromService(InProcessServerBuilder.forName(name).directExecutor(), service)
      val channel = ZManagedChannel(InProcessChannelBuilder.forName(name).directExecutor())
      val request = EchoRequest2026(value = Some(""))
      for {
        _        <- server.build
        client   <- ZioEcho2026.Echo2026Client.scoped(channel)
        response <- client.echo(request)
      } yield assertTrue(response.value.contains(""))
    }
  }
}
