import type {WebClient} from "../clients/web/WebClient"
import {FetchWebClient} from "../clients/web/FetchWebClient"
import {LogService} from "./LogService"
import {DataIndexerClient} from "../clients/dataIndexer/DataIndexerClient"
import {DataIndexerService} from "./DataIndexerService"

export class DI {

  static readonly log: LogService = new LogService()

  static readonly webClient: WebClient = new FetchWebClient(DI.getBaseUrl(), DI.log)

  private static readonly dataIndexerClient: DataIndexerClient = new DataIndexerClient(this.webClient)

  static readonly dataIndexerService: DataIndexerService = new DataIndexerService(DI.dataIndexerClient)


  private static getBaseUrl(): string {
    let { baseUrl, applicationPort } = DI.determineBackendHost()
    const port = import.meta.env.VITE_BACKEND_PORT

    if (port) {
      baseUrl += ":" + port
    } else if (applicationPort != "80" && applicationPort != "443") {
      baseUrl += ":" + applicationPort
    }

    baseUrl += "/data-indexer/api/v1"

    return baseUrl
  }

  private static determineBackendHost(): { baseUrl: string, applicationPort: string } {
    const fileUrl = new URL(import.meta.url)
    const applicationPort = fileUrl.port

    const configuredHost = import.meta.env.VITE_BACKEND_HOST
    if (configuredHost) {
      return { baseUrl: configuredHost, applicationPort: applicationPort }
    }

    return { baseUrl: `${fileUrl.protocol}//${fileUrl.hostname}`, applicationPort: applicationPort }
  }

}