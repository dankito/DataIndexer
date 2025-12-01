import {DataIndexerClient} from "../clients/dataIndexer/DataIndexerClient"
import {FileInfo} from "../model/FileInfo"

export class DataIndexerService {

  constructor(private readonly client: DataIndexerClient) { }


  async search(query: string): Promise<FileInfo[]> {
    return this.client.search(query)
  }

}