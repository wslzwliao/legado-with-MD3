/*
 * Copyright (C) 2020 w568w
 */
package io.legado.app.api

import android.content.ContentProvider
import android.content.ContentValues
import android.content.UriMatcher
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import com.google.gson.Gson
import io.legado.app.api.controller.BookController
import io.legado.app.api.controller.BookSourceController
import io.legado.app.api.controller.GeneratedImageController
import io.legado.app.model.ReadBook
import io.legado.app.api.controller.RssSourceController
import kotlinx.coroutines.runBlocking

/**
 * Export book data to other app.
 */
class ReaderProvider : ContentProvider() {
    private enum class RequestCode {
        SaveBookSource, SaveBookSources, DeleteBookSources, GetBookSource, GetBookSources,
        SaveRssSource, SaveRssSources, DeleteRssSources, GetRssSource, GetRssSources,
        SaveBook, GetBookshelf, RefreshToc, GetChapterList, GetBookContent, GetBookCover,
        SaveBookProgress, ApiInfo, SaveGeneratedImage, GetGeneratedImages, DeleteGeneratedImage,
        GetChapterPagination
    }

    private val postBodyKey = "json"
    private val sMatcher by lazy {
        UriMatcher(UriMatcher.NO_MATCH).apply {
            "${context?.applicationInfo?.packageName}.readerProvider".also { authority ->
                addURI(authority, "bookSource/insert", RequestCode.SaveBookSource.ordinal)
                addURI(authority, "bookSources/insert", RequestCode.SaveBookSources.ordinal)
                addURI(authority, "bookSources/delete", RequestCode.DeleteBookSources.ordinal)
                addURI(authority, "bookSource/query", RequestCode.GetBookSource.ordinal)
                addURI(authority, "bookSources/query", RequestCode.GetBookSources.ordinal)
                addURI(authority, "rssSource/insert", RequestCode.SaveRssSource.ordinal)
                addURI(authority, "rssSources/insert", RequestCode.SaveRssSources.ordinal)
                addURI(authority, "rssSources/delete", RequestCode.DeleteRssSources.ordinal)
                addURI(authority, "rssSource/query", RequestCode.GetRssSource.ordinal)
                addURI(authority, "rssSources/query", RequestCode.GetRssSources.ordinal)
                addURI(authority, "book/insert", RequestCode.SaveBook.ordinal)
                addURI(authority, "books/query", RequestCode.GetBookshelf.ordinal)
                addURI(authority, "book/refreshToc/query", RequestCode.RefreshToc.ordinal)
                addURI(authority, "book/chapter/query", RequestCode.GetChapterList.ordinal)
                addURI(authority, "book/content/query", RequestCode.GetBookContent.ordinal)
                addURI(authority, "book/cover/query", RequestCode.GetBookCover.ordinal)
                addURI(authority, "api/info", RequestCode.ApiInfo.ordinal)
                addURI(authority, "generatedImage/insert", RequestCode.SaveGeneratedImage.ordinal)
                addURI(authority, "generatedImages/query", RequestCode.GetGeneratedImages.ordinal)
                addURI(authority, "generatedImage/delete", RequestCode.DeleteGeneratedImage.ordinal)
                addURI(authority, "book/pagination/query", RequestCode.GetChapterPagination.ordinal)
            }
        }
    }

    override fun onCreate(): Boolean {
        context?.let { context ->
            ShortCuts.buildShortCuts(context)
        }
        return false
    }

    override fun delete(
        uri: Uri,
        selection: String?,
        selectionArgs: Array<String>?
    ): Int {
        if (sMatcher.match(uri) < 0) return -1
        var deletedGeneratedImage = 0
        when (RequestCode.entries[sMatcher.match(uri)]) {
            RequestCode.DeleteBookSources -> BookSourceController.deleteSources(selection)
            RequestCode.DeleteRssSources -> RssSourceController.deleteSources(selection)
            RequestCode.DeleteGeneratedImage -> context?.let { appContext ->
                val id = uri.getQueryParameter("id") ?: selection
                val previous = GeneratedImageController.findById(appContext, id)
                val result = GeneratedImageController.delete(appContext, id)
                if (result.isSuccess) {
                    deletedGeneratedImage = 1
                    previous?.let { ReadBook.onGeneratedImagesChanged(it.bookUrl, it.chapterIndex) }
                }
            }
            else -> throw IllegalStateException(
                "Unexpected value: " + RequestCode.entries[sMatcher.match(uri)].name
            )
        }
        return deletedGeneratedImage
    }

    override fun getType(uri: Uri) = throw UnsupportedOperationException("Not yet implemented")

    override fun insert(uri: Uri, values: ContentValues?): Uri? {
        if (sMatcher.match(uri) < 0) return null
        var insertedGeneratedImageId: String? = null
        runBlocking {
            when (RequestCode.entries[sMatcher.match(uri)]) {
                RequestCode.SaveBookSource -> values?.let {
                    BookSourceController.saveSource(values.getAsString(postBodyKey))
                }

                RequestCode.SaveBookSources -> values?.let {
                    BookSourceController.saveSources(values.getAsString(postBodyKey))
                }

                RequestCode.SaveRssSource -> values?.let {
                    RssSourceController.saveSource(values.getAsString(postBodyKey))
                }

                RequestCode.SaveRssSources -> values?.let {
                    RssSourceController.saveSources(values.getAsString(postBodyKey))
                }

                RequestCode.SaveBook -> values?.let {
                    BookController.saveBook(values.getAsString(postBodyKey))
                }

                RequestCode.SaveBookProgress -> values?.let {
                    BookController.saveBookProgress(values.getAsString(postBodyKey))
                }

                RequestCode.SaveGeneratedImage -> context?.let { appContext ->
                    val result = GeneratedImageController.register(appContext, values?.getAsString(postBodyKey))
                    if (!result.isSuccess) throw IllegalArgumentException(result.errorMsg)
                    insertedGeneratedImageId = result.data?.id
                    result.data?.let { ReadBook.onGeneratedImagesChanged(it.bookUrl, it.chapterIndex) }
                }

                else -> throw IllegalStateException(
                    "Unexpected value: " + RequestCode.entries[sMatcher.match(uri)].name
                )
            }
        }
        return insertedGeneratedImageId?.let { Uri.withAppendedPath(uri, it) }
    }

    override fun query(
        uri: Uri, projection: Array<String>?, selection: String?,
        selectionArgs: Array<String>?, sortOrder: String?
    ): Cursor? {
        val map: MutableMap<String, ArrayList<String>> = HashMap()
        uri.getQueryParameter("url")?.let {
            map["url"] = arrayListOf(it)
        }
        uri.getQueryParameter("index")?.let {
            map["index"] = arrayListOf(it)
        }
        uri.getQueryParameter("path")?.let {
            map["path"] = arrayListOf(it)
        }
        uri.getQueryParameter("format")?.let {
            map["format"] = arrayListOf(it)
        }
        return if (sMatcher.match(uri) < 0) null else when (RequestCode.entries[sMatcher.match(uri)]) {
            RequestCode.GetBookSource -> SimpleCursor(BookSourceController.getSource(map))
            RequestCode.GetBookSources -> SimpleCursor(BookSourceController.sources)
            RequestCode.GetRssSource -> SimpleCursor(RssSourceController.getSource(map))
            RequestCode.GetRssSources -> SimpleCursor(RssSourceController.sources)
            RequestCode.GetBookshelf -> SimpleCursor(BookController.getBookshelf(map))
            RequestCode.GetBookContent -> SimpleCursor(BookController.getBookContent(map))
            RequestCode.RefreshToc -> SimpleCursor(BookController.refreshToc(map))
            RequestCode.GetChapterList -> SimpleCursor(BookController.getChapterList(map))
            RequestCode.GetBookCover -> SimpleCursor(BookController.getCover(map))
            RequestCode.ApiInfo -> SimpleCursor(GeneratedImageController.apiInfo())
            RequestCode.GetGeneratedImages -> SimpleCursor(context?.let {
                GeneratedImageController.query(
                    it,
                    uri.getQueryParameter("bookUrl"),
                    uri.getQueryParameter("chapterIndex")?.toIntOrNull(),
                )
            })
            RequestCode.GetChapterPagination -> {
                val bookUrl = uri.getQueryParameter("url")
                val chapterIndex = uri.getQueryParameter("index")?.toIntOrNull()
                if (bookUrl.isNullOrBlank() || chapterIndex == null || chapterIndex < 0) {
                    SimpleCursor(GeneratedImageController.ProviderResponse<ChapterPaginationResult>(
                        isSuccess = false,
                        errorMsg = "Missing or invalid url/index",
                    ))
                } else {
                    if (uri.getQueryParameter("request") == "true") {
                        ReadBook.requestChapterPagination(bookUrl, chapterIndex)
                    }
                    val isActiveBook = ReadBook.book?.bookUrl == bookUrl
                    val snapshot = if (isActiveBook) ReadBook.readerPagination(chapterIndex) else null
                    val result = when {
                        !isActiveBook -> ChapterPaginationResult("unavailable", chapterIndex)
                        snapshot == null -> ChapterPaginationResult("pending", chapterIndex)
                        else -> ChapterPaginationResult(
                            status = "ready",
                            chapterIndex = snapshot.chapterIndex,
                            pageStarts = snapshot.pageStarts,
                            contentEnd = snapshot.contentEnd,
                            generation = snapshot.generation,
                        )
                    }
                    SimpleCursor(GeneratedImageController.ProviderResponse(
                        isSuccess = true,
                        data = result,
                    ))
                }
            }
            else -> throw IllegalStateException(
                "Unexpected value: " + RequestCode.entries[sMatcher.match(uri)].name
            )
        }
    }

    override fun update(
        uri: Uri, values: ContentValues?, selection: String?,
        selectionArgs: Array<String>?
    ) = throw UnsupportedOperationException("Not yet implemented")


    private data class ChapterPaginationResult(
        val status: String,
        val chapterIndex: Int,
        val pageStarts: List<Int> = emptyList(),
        val contentEnd: Int = 0,
        val generation: Long = 0L,
    )

    /**
     * Simple inner class to deliver json callback data.
     *
     * Only getString() makes sense.
     */
    private class SimpleCursor(data: Any?) : MatrixCursor(arrayOf("result"), 1) {

        private val mData: String = Gson().toJson(data)

        init {
            addRow(arrayOf(mData))
        }

    }
}
