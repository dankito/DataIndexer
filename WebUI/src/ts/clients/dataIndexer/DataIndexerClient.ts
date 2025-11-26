import type {WebClient} from "../web/WebClient"
import {FileDataIndexDto} from "./dto/FileDataIndexDto"
import {WebRequest} from "../web/WebRequest"
import {FileInfo} from "../../model/FileInfo"

export class DataIndexerClient {

  constructor(private readonly webClient: WebClient) { }


  async search(query: string): Promise<FileInfo[]> {
    const jsObjects: FileInfo[] = await this.webClient.get(`/index?query=${query}`)

    return jsObjects.map(file => FileInfo.fromJsObject(file))
  }

  async index(name: string, path: string) {
    await this.webClient.post(new WebRequest("/index", new FileDataIndexDto(name, path)))
  }

}