<script lang="ts">
  import {FileInfo} from "../../ts/model/FileInfo"

  let { item }: { item: FileInfo } = $props()
</script>

<div class="flex flex-col w-full  border-t border-zinc-200 even:bg-zinc-100/50 hover:bg-zinc-200/5 px-2 py-1.5">
  <div class="flex items-center mb-1">
    <div class="font-bold">{ item.filename }</div>
  </div>

  <div class="flex items-center">
    <div>{ item.pathRelativeToBaseFolder }</div>
  </div>
</div>