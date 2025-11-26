import type {WebClient} from "../clients/web/WebClient"
import {FetchWebClient} from "../clients/web/FetchWebClient"
import {LogService} from "./LogService"
import {DataIndexerClient} from "../clients/dataIndexer/DataIndexerClient"

export class DI {

  static readonly log: LogService = new LogService()

  static readonly webClient: WebClient = new FetchWebClient(DI.getBaseUrl(), DI.log)

  static readonly dataIndexerClient: DataIndexerClient = new DataIndexerClient(this.webClient)


  private static getBaseUrl(): string {
    let baseUrl = DI.determineBackendHost()
    const port = import.meta.env.VITE_BACKEND_PORT

    if (port) {
      baseUrl += ":" + port
    }

    baseUrl += "/data-indexer/api/v1"

    return baseUrl
  }

  private static determineBackendHost(): string {
    const configuredHost = import.meta.env.VITE_BACKEND_HOST
    if (configuredHost) {
      return configuredHost
    }

    const fileUrl = new URL(import.meta.url)

    return `${fileUrl.protocol}//${fileUrl.hostname}`
  }

}