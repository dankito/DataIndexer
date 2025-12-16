package net.dankito.datafinder.search

import net.codinux.log.logger
import net.dankito.datafinder.contenttextractor.file.ContentExtractionState
import net.dankito.datafinder.contenttextractor.file.FileContentExtractionResult
import net.dankito.datafinder.filesystem.FileInfo
import net.dankito.datafinder.filter.FilterCategory
import net.dankito.datafinder.filter.FilterOperator
import net.dankito.datafinder.filter.IndexItemsFilter
import net.dankito.datafinder.index.DataIndex
import net.dankito.datafinder.index.IndexedItem
import net.dankito.datafinder.serialization.Serializer
import net.dankito.datetime.toJavaInstant
import net.dankito.datetime.toKmpInstant
import net.dankito.utils.lucene.index.DocumentsWriter
import net.dankito.utils.lucene.index.FieldBuilder
import net.dankito.utils.lucene.search.FieldMapper
import net.dankito.utils.lucene.search.QueryBuilder
import net.dankito.utils.lucene.search.SearchConfig
import net.dankito.utils.lucene.search.SearchResults
import net.dankito.utils.lucene.search.Searcher
import org.apache.lucene.analysis.standard.StandardAnalyzer
import org.apache.lucene.document.StoredField
import org.apache.lucene.index.IndexWriterConfig
import org.apache.lucene.index.IndexableField
import org.apache.lucene.index.Term
import org.apache.lucene.search.BooleanClause
import org.apache.lucene.search.BooleanQuery
import org.apache.lucene.search.IndexSearcher
import org.apache.lucene.search.Query
import org.apache.lucene.search.TermQuery
import java.nio.file.Path
import java.util.concurrent.CopyOnWriteArraySet
import kotlin.io.path.createDirectories

open class LuceneFullTextSearchService(
    indexFolder: Path,
    protected val serializer: Serializer,
) : FullTextSearchService {

    companion object {
        const val DataModelVersion = 1

        private val PrefixSearchFields = setOf(FilterCategory.IndexName, FilterCategory.MimeType, FilterCategory.LanguageIsoCode, FilterCategory.ErrorType)
    }

    private val writer = DocumentsWriter(indexFolder.also { it.createDirectories() }, config = IndexWriterConfig(StandardAnalyzer()).apply {
        openMode = IndexWriterConfig.OpenMode.CREATE_OR_APPEND

        maxBufferedDocs = 1_000 // writing index more often from memory to disk to minimize risk of OutOfMemoryException
    })

    private val fieldBuilder = FieldBuilder()

    private val queryBuilder = QueryBuilder()

    private val searcher = Searcher(writer)

    private val fieldMapper = FieldMapper()

    private val indexChangedListeners = CopyOnWriteArraySet<() -> Unit>()

    private val log by logger()


    init {
        writer.addIndexChangedListener {
            indexChangedListeners.toList().onEach { it() }
        }
    }


    override fun addIndexChangedListener(listener: () -> Unit) {
        indexChangedListeners.add(listener)
    }


    override fun index(index: DataIndex, file: FileInfo, content: FileContentExtractionResult?) {
        val id = createItemId(index, file)
        val contentExtractionState = content?.contentExtractionState ?: ContentExtractionState.NotTriedToExtractContentYet

        val fields = mutableListOf(
            listOf(StoredField(Fields.ItemId, id)),
            fieldBuilder.intField(Fields.DataModelVersion, DataModelVersion, true),
            listOf(StoredField(Fields.IndexedItem, createRestorableIndexedItem(index, file, content))),

            // index
            listOf(fieldBuilder.keywordField(Fields.IndexId, index.id, false)),
            // TODO: if we use different indices for each type then we can ignore this field
            listOf(fieldBuilder.keywordField(Fields.IndexType, index.type.toString(), false)),

            // FileInfo
            listOf(fieldBuilder.storedField(Fields.AbolutePath, file.absolutePath)),
            listOf(fieldBuilder.keywordField(Fields.RelativePath, file.pathRelativeToBaseFolder.lowercase(), false)),
            listOf(fieldBuilder.textField(Fields.Filename, file.filename, false)),
            listOf(fieldBuilder.keywordField(Fields.FilenameKeyword, file.filename.lowercase(), false)),
            nullable(fieldBuilder.nullableKeywordField(Fields.FileExtension, file.extension, false)),
            fieldBuilder.longField(Fields.FileSize, file.size, true, true),

            fieldBuilder.instantField(Fields.CreatedAt, file.createdAt.toJavaInstant(), false, true),
            fieldBuilder.instantField(Fields.LastModifiedAt, file.lastModifiedAt.toJavaInstant(), true, true),

            // content
            nullable(fieldBuilder.nullableKeywordField(Fields.ContentExtractionState, contentExtractionState.name, false)),
            nullable(fieldBuilder.nullableFullTextSearchField(Fields.Content, content?.content, false)),
            fieldBuilder.intField(Fields.ContentLength, content?.content?.length ?: -1, true, true),
        )

        addMetadata(fields, file, content)

        // updateDocument() is actually a upsert(), that means if no document of that ID exist then it simply gets inserted
        writer.updateDocument(Fields.ItemId, id, fields.flatten())
    }

    protected open fun addMetadata(fields: MutableList<List<IndexableField>>, file: FileInfo, content: FileContentExtractionResult?) {
        fields.apply {
            // file metadata
            add(listOf(fieldBuilder.keywordField(Fields.FileTypeCategory, file.category.name, false)))
            content?.fileMetadata?.let { fileMetadata ->
                add(nullable(fieldBuilder.nullableKeywordField(Fields.MimeType, fileMetadata.mimeType, false)))
                add(nullable(fieldBuilder.nullableKeywordField(Fields.LanguageIsoCode, fileMetadata.languageIsoCode, false)))
                add(listOf(fieldBuilder.keywordField(Fields.IsEncrypted, fileMetadata.isEncrypted.toString(), false)))

                add(nullable(fieldBuilder.nullableKeywordField(Fields.ExtractionErrorType, fileMetadata.extractionError?.let { it.originalException?.javaClass?.name ?: it.type }, false)))
                add(nullable(fieldBuilder.nullableKeywordField(Fields.ExtractionErrorMessage, fileMetadata.extractionError?.message, false)))
            }

            content?.imageMetadata?.let { imageMetadata ->
                // TODO: index as sortable?
//                add(nullable(fieldBuilder.nullableIntField(Fields.ImageHeight, imageMetadata.height)))
//                add(nullable(fieldBuilder.nullableIntField(Fields.ImageWidth, imageMetadata.width)))
            }

            content?.audioMetadata?.let { audioMetadata ->
                add(nullable(fieldBuilder.nullableIntField(Fields.Duration, audioMetadata.durationSeconds)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Artist, audioMetadata.artist, false)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Title, audioMetadata.title, false)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Album, audioMetadata.album, false)))
//                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.ReleaseDate, audioMetadata.releaseDate, false))) // TODO
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Genre, audioMetadata.genre, false)))
            }

            content?.videoMetadata?.let { videoMetadata ->
                add(nullable(fieldBuilder.nullableIntField(Fields.Duration, videoMetadata.durationSeconds)))
                // TODO: index as sortable?
//                add(nullable(fieldBuilder.nullableIntField(Fields.ImageHeight, videoMetadata.imageHeight)))
//                add(nullable(fieldBuilder.nullableIntField(Fields.ImageWidth, videoMetadata.imageWidth)))

                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Title, videoMetadata.title, false)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Subject, videoMetadata.subject, false)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Genre, videoMetadata.genre, false)))
                add(nullable(fieldBuilder.nullableKeywordField(Fields.LanguageIsoCode, videoMetadata.language, false)))
            }

            content?.documentMetadata?.let { documentMetadata ->
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Title, documentMetadata.title, false)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Author, documentMetadata.author, false)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Subject, documentMetadata.subject, false)))
                add(nullable(fieldBuilder.nullableFullTextSearchField(Fields.Description, documentMetadata.description, false)))
                add(fieldBuilder.keywordField(Fields.Keywords, documentMetadata.keywords.toList(), false))
            }
        }

    }

    protected open fun createItemId(index: DataIndex, file: FileInfo): String =
        "${index.id}_${file.absolutePath}"

    private fun createRestorableIndexedItem(index: DataIndex, file: FileInfo, content: FileContentExtractionResult?): String {
        val indexedItem = IndexedItem(index.id, file.absolutePath,
            content?.contentExtractionState ?: ContentExtractionState.NotTriedToExtractContentYet,
            content?.content?.length, file, content?.fileMetadata,
            content?.documentMetadata, content?.imageMetadata, content?.audioMetadata, content?.videoMetadata)

        return serializer.serialize(indexedItem)
    }

    protected open fun nullable(field: IndexableField?): List<IndexableField> =
        field?.let { listOf(field) } ?: emptyList()



    override fun getItemsRecencyInfo(index: DataIndex): List<ItemRecencyInfo> {
        val luceneQuery = queryBuilder.exact(Fields.IndexId, index.id)
        val searchResults = searcher.search(SearchConfig(luceneQuery, Int.MAX_VALUE))

        return searchResults.hits.map { hit ->
            val path = fieldMapper.string(hit, Fields.AbolutePath)
            val lastModifiedAt = fieldMapper.instant(hit, Fields.LastModifiedAt).toKmpInstant()
            val fileSize = fieldMapper.long(hit, Fields.FileSize)

            ItemRecencyInfo(path, lastModifiedAt, fileSize)
        }
    }


    override fun search(filter: IndexItemsFilter): List<IndexedItem> {
        val luceneQuery = createLuceneQuery(filter)

        return search(luceneQuery)
    }

    protected open fun createLuceneQuery(filter: IndexItemsFilter): Query =
        if (filter.query.isBlank() && filter.filters.isEmpty()) {
            queryBuilder.allDocuments()
        } else {
            createLuceneQueryForNonEmptyFilter(filter)
        }

    protected fun createLuceneQueryForNonEmptyFilter(filter: IndexItemsFilter): Query = BooleanQuery.Builder().apply {
        val searchTerm = filter.query.lowercase()
        val terms = searchTerm.split(' ').map { it.trim() }

        if (filter.query.isNotBlank()) {
            add(BooleanQuery.Builder().apply {
                add(fullTextQuery(Fields.Filename, terms), BooleanClause.Occur.SHOULD)
                add(queryBuilder.startsWith(Fields.FilenameKeyword, searchTerm), BooleanClause.Occur.SHOULD)

                add(queryBuilder.startsWith(Fields.RelativePath, searchTerm), BooleanClause.Occur.SHOULD)

                add(fullTextQuery(Fields.Content, terms), BooleanClause.Occur.SHOULD)

                addMetadataQueries(this, filter, searchTerm, terms)
            }.build(), BooleanClause.Occur.MUST)
        }

        if (filter.filters.isNotEmpty()) {
            add(createFilterTermsQuery(filter), BooleanClause.Occur.MUST)
        }
    }.build()

    protected open fun createFilterTermsQuery(filter: IndexItemsFilter): Query = BooleanQuery.Builder().apply {
        filter.filters.forEach { filterTerm ->
            val fieldName = getFieldForCategory(filterTerm.category)

            if (filterTerm.values.valuesAsEnum.isNotEmpty()) {
                val values = filterTerm.values.valuesAsEnum.map { it.toString() }.toSet()
                if (filterTerm.operator == FilterOperator.Equals) {
                    addMatchesAnyQueries(this, fieldName, values, ignoreCase = false)
                } else if (filterTerm.operator == FilterOperator.NotEquals) {
                    addMayNotEqualQueries(this, fieldName, values, ignoreCase = false)
                }
            } else if (filterTerm.values.valuesAsLong.isNotEmpty()) {
                val value = filterTerm.values.valuesAsLong.first()
                if (filterTerm.operator == FilterOperator.Equals) {
                    add(queryBuilder.matches(fieldName, value), BooleanClause.Occur.MUST)
                } else if (filterTerm.operator == FilterOperator.NotEquals) {
                    add(queryBuilder.matches(fieldName, value), BooleanClause.Occur.MUST_NOT)
                } else if (filterTerm.operator == FilterOperator.LessThan) {
                    add(queryBuilder.lessOrEqual(fieldName, value), BooleanClause.Occur.MUST)
                } else if (filterTerm.operator == FilterOperator.GreaterThan) {
                    add(queryBuilder.greaterOrEqual(fieldName, value), BooleanClause.Occur.MUST)
                }
            } else if (filterTerm.values.valuesAsInt.isNotEmpty()) {
                val value = filterTerm.values.valuesAsInt.first()
                if (filterTerm.operator == FilterOperator.Equals) {
                    add(queryBuilder.matches(fieldName, value), BooleanClause.Occur.MUST)
                } else if (filterTerm.operator == FilterOperator.NotEquals) {
                    add(queryBuilder.matches(fieldName, value), BooleanClause.Occur.MUST_NOT)
                } else if (filterTerm.operator == FilterOperator.LessThan) {
                    add(queryBuilder.lessOrEqual(fieldName, value), BooleanClause.Occur.MUST)
                } else if (filterTerm.operator == FilterOperator.GreaterThan) {
                    add(queryBuilder.greaterOrEqual(fieldName, value), BooleanClause.Occur.MUST)
                }
            } else if (filterTerm.values.valuesAsInstant.isNotEmpty()) {
                val value = filterTerm.values.valuesAsInstant.first().toJavaInstant()
                if (filterTerm.operator == FilterOperator.Equals) {
                    add(queryBuilder.matches(fieldName, value), BooleanClause.Occur.MUST)
                } else if (filterTerm.operator == FilterOperator.NotEquals) {
                    add(queryBuilder.matches(fieldName, value), BooleanClause.Occur.MUST_NOT)
                } else if (filterTerm.operator == FilterOperator.LessThan) {
                    add(queryBuilder.before(fieldName, value), BooleanClause.Occur.MUST)
                } else if (filterTerm.operator == FilterOperator.GreaterThan) {
                    add(queryBuilder.after(fieldName, value), BooleanClause.Occur.MUST)
                }
            } else if (filterTerm.values.valuesAsString.isNotEmpty()) {
                val queryType = if (filterTerm.category == FilterCategory.ErrorMessage) QueryType.FullTextSearch
                                else if (filterTerm.category in PrefixSearchFields) QueryType.StartsWith
                                else QueryType.ExactMatch
                if (filterTerm.operator == FilterOperator.Equals) {
                    addMatchesAnyQueries(this, fieldName, filterTerm.values.valuesAsString, queryType)
                } else if (filterTerm.operator == FilterOperator.NotEquals) {
                    addMayNotEqualQueries(this, fieldName, filterTerm.values.valuesAsString, queryType)
                }
            }
        }
    }.build()

    protected open fun getFieldForCategory(category: FilterCategory): String = when (category) {
        FilterCategory.IndexName -> Fields.IndexId
        FilterCategory.IndexType -> Fields.IndexType

        FilterCategory.FileExtension -> Fields.FileExtension
        FilterCategory.FileSize -> Fields.FileSize
        FilterCategory.CreatedAt -> Fields.CreatedAt
        FilterCategory.LastModifiedAt -> Fields.LastModifiedAt

        FilterCategory.ContentExtractionState -> Fields.ContentExtractionState
        FilterCategory.ContentLength -> Fields.ContentLength

        FilterCategory.FileTypeCategory -> Fields.FileTypeCategory
        FilterCategory.MimeType -> Fields.MimeType
        FilterCategory.LanguageIsoCode -> Fields.LanguageIsoCode
        FilterCategory.IsEncrypted -> Fields.IsEncrypted

        FilterCategory.ErrorType -> Fields.ExtractionErrorType
        FilterCategory.ErrorMessage -> Fields.ExtractionErrorMessage

        FilterCategory.Unknown -> "" // should never come to there
    }

    protected open fun addMetadataQueries(builder: BooleanQuery.Builder, filter: IndexItemsFilter, searchTerm: String, terms: Iterable<String>) {
        builder.add(fullTextQuery(Fields.Artist, terms), BooleanClause.Occur.SHOULD)
        builder.add(fullTextQuery(Fields.Title, terms), BooleanClause.Occur.SHOULD)
        builder.add(fullTextQuery(Fields.Album, terms), BooleanClause.Occur.SHOULD)
        builder.add(fullTextQuery(Fields.Genre, terms), BooleanClause.Occur.SHOULD)

        builder.add(fullTextQuery(Fields.Author, terms), BooleanClause.Occur.SHOULD)
        builder.add(fullTextQuery(Fields.Subject, terms), BooleanClause.Occur.SHOULD)
        builder.add(fullTextQuery(Fields.Description, terms), BooleanClause.Occur.SHOULD)
        builder.add(queryBuilder.startsWith(Fields.Keywords, searchTerm), BooleanClause.Occur.SHOULD)
        builder.add(queryBuilder.startsWith(Fields.LanguageIsoCode, searchTerm), BooleanClause.Occur.SHOULD)
    }

    protected open fun addMatchesAnyQueries(builder: BooleanQuery.Builder, fieldName: String, values: Set<String>, queryType: QueryType = QueryType.ExactMatch, ignoreCase: Boolean = true) {
        if (values.isNotEmpty()) {
            val matchesBuilder = BooleanQuery.Builder()
            values.forEach { value ->
                matchesBuilder.add(createQueryForTerm(fieldName, value, queryType, ignoreCase), BooleanClause.Occur.SHOULD)
            }

            builder.add(matchesBuilder.build(), BooleanClause.Occur.MUST)
        }
    }

    protected open fun addMayNotEqualQueries(builder: BooleanQuery.Builder, fieldName: String, values: Set<String>, queryType: QueryType = QueryType.ExactMatch, ignoreCase: Boolean = true) {
        values.forEach { value ->
            builder.add(createQueryForTerm(fieldName, value, queryType, ignoreCase), BooleanClause.Occur.MUST_NOT)
        }
    }

    protected open fun createQueryForTerm(fieldName: String, value: String, type: QueryType = QueryType.ExactMatch, ignoreCase: Boolean = true): Query = when (type) {
        QueryType.ExactMatch -> queryBuilder.exact(fieldName, value, ignoreCase)
        QueryType.StartsWith -> queryBuilder.startsWith(fieldName, value, ignoreCase)
        QueryType.FullTextSearch -> queryBuilder.fulltextQuery(fieldName, value)
    }

    protected open fun fullTextQuery(fieldName: String, terms: Iterable<String>): Query = BooleanQuery.Builder().apply {
        terms.forEach { term ->
            add(queryBuilder.fulltextQuery(fieldName, term), BooleanClause.Occur.MUST)
        }
    }.build()

    protected open fun search(luceneQuery: Query): List<IndexedItem> {
        val searchResults = searcher.search(SearchConfig(luceneQuery, Int.MAX_VALUE))

        return mapSearchResults(searchResults)
    }

    protected open fun mapSearchResults(results: SearchResults): List<IndexedItem> = results.hits.map { hit ->
        val source = fieldMapper.string(hit, Fields.IndexedItem)

        serializer.deserialize(source, IndexedItem::class)
    }


    override fun getIndexData() = IndexData(
        fileExtensions = getAllValuesOfField(Fields.FileExtension),

        mimeTypes = getAllValuesOfField(Fields.MimeType),
        fileTypeCategories = getAllValuesOfField(Fields.FileTypeCategory),
        languageIsoCodes = getAllValuesOfField(Fields.LanguageIsoCode),

        errorTypes = getAllValuesOfField(Fields.ExtractionErrorType),
        errorMessages = getAllValuesOfField(Fields.ExtractionErrorMessage),

        countEncryptedFiles = getCountFilesMatching(Fields.IsEncrypted, "true"),
        countFilesContentHasNotBeenExtractedYet = getCountFilesMatching(Fields.ContentExtractionState, ContentExtractionState.NotTriedToExtractContentYet.name),
        countFilesContentExtractionFailed = getCountFilesMatching(Fields.ContentExtractionState, ContentExtractionState.ContentExtractionFailed.name),
        countFilesContentPartiallyExtracted = getCountFilesMatching(Fields.ContentExtractionState, ContentExtractionState.ContentPartiallyExtracted.name),
        countFilesContentFullyExtracted = getCountFilesMatching(Fields.ContentExtractionState, ContentExtractionState.ContentFullyExtracted.name),
    )

    protected open fun getCountFilesMatching(fieldName: String, value: String): Int {
        val query = TermQuery(Term(fieldName, value))

        return IndexSearcher(searcher.getIndexReader()).count(query)
    }

    protected open fun getAllValuesOfField(fieldName: String): Set<String> {
        val result = mutableSetOf<String>()

        for (leaf in searcher.getIndexReader().leaves()) {
            val leafReader = leaf.reader()
            val terms = leafReader.terms(fieldName) ?: continue
            val iterator = terms.iterator()

            var term = iterator.next()
            while (term != null) {
                result.add(term.utf8ToString())
                term = iterator.next()
            }
        }

        return result
    }


    override fun deleteAllItemsOfIndex(index: DataIndex) {
        writer.deleteDocuments(Term(Fields.IndexId, index.id))

        commitChanges()
    }

    override fun removeItem(index: DataIndex, path: net.dankito.datafinder.filesystem.Path) {
        val query = BooleanQuery.Builder().apply {
            add(queryBuilder.exact(Fields.IndexId, index.id), BooleanClause.Occur.MUST)
            add(queryBuilder.exact(Fields.AbolutePath, path), BooleanClause.Occur.MUST)
        }.build()

        writer.deleteDocuments(query)
    }


    override fun commitChanges() {
        log.info { "Optimizing Lucene index ..." }

        // optimizing index is costly and may an overperformance, but in each case call writer.flushChangesToDisk(),
        // so that segment files get written to disk (instead of being kept non-persisted in memory), which .optimizeIndex() also does
        writer.optimizeIndex()
    }

    override fun close() {
        log.info { "Closing Lucene index" }

        // important, writes segments from memory to disk
        writer.close()

        log.info { "Closed Lucene index" }
    }

}