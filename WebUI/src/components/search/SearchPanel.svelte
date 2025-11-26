<script lang="ts">
  import {DI} from "../../ts/service/DI"
  import TextInput from "../common/form/TextInput.svelte"
  import {FileInfo} from "../../ts/model/FileInfo"
  import Card from "../common/form/Card.svelte"
  import SearchResultListItem from "./SearchResultListItem.svelte"

  let query: string = $state("")
  let searchResult: FileInfo[] = $state([])

  const service = DI.dataIndexerService


  async function queryChanged(query: string) {
    searchResult = await service.search(query)
  }
</script>


<div class="flex flex-col w-full h-full">
  <Card classes="shrink-0 w-full flex items-center px-3 py-2">
      <div class="mr-2">Search</div>
      <TextInput classes="grow" bind:value={query} placeholder="Search your files, data, ..." enterKeyType="search" onChange={queryChanged} />
  </Card>

  <Card classes="grow min-h-0 mt-3">
    <div class="overflow-y-auto">
      {#each searchResult as result (result)}
        <SearchResultListItem item={result} />
      {/each}
    </div>
  </Card>
</div>