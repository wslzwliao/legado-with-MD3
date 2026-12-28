# 阅读[API](/app/src/main/java/io/legado/app/api/controller)

## 对于[Web](/app/src/main/java/io/legado/app/web/)的配置

您需要先在设置中启用"Web 服务"。

## 使用

### Web

以下说明假设您的操作在本机进行，且开放端口为1234。  
如果您要从远程计算机访问[阅读]()，请将`127.0.0.1`替换成手机IP。

#### 插入单个书源

请求BODY内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/BookSource.kt)

```
URL = http://127.0.0.1:1234/saveBookSource
Method = POST
```

#### 插入多个书源or订阅源

请求BODY内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/BookSource.kt)，**为数组格式**。

```
URL = http://127.0.0.1:1234/saveBookSources
URL = http://127.0.0.1:1234/saveRssSources
Method = POST
```

#### 获取书源

```
URL = http://127.0.0.1:1234/getBookSource?url=xxx
URL = http://127.0.0.1:1234/getRssSource?url=xxx
Method = GET
``` 

#### 获取所有书源or订阅源

```
URL = http://127.0.0.1:1234/getBookSources
URL = http://127.0.0.1:1234/getRssSources
Method = GET
```

#### 删除多个书源or订阅源

请求BODY内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/BookSource.kt)，**为数组格式**。

```
URL = http://127.0.0.1:1234/deleteBookSources
URL = http://127.0.0.1:1234/deleteRssSources
Method = POST
```

#### 调试源

key为书源搜索关键词，tag为源链接

```
URL = ws://127.0.0.1:1235/bookSourceDebug
URL = ws://127.0.0.1:1235/rssSourceDebug
Message = { key: [String], tag: [String] }
```

#### 获取替换规则

```
URL = http://127.0.0.1:1234/getReplaceRules
Method = GET
```

#### 替换规则管理

请求BODY内容为`JSON`字符串，  
替换规则参考[这个文件](/app/src/main/java/io/legado/app/data/entities/ReplaceRule.kt)。

##### 删除

```
URL = http://127.0.0.1:1234/deleteReplaceRule
Method = POST
Body = [ReplaceRule]
```
##### 插入

```
URL = http://127.0.0.1:1234/saveReplaceRule
Method = POST
Body = [ReplaceRule]
```

##### 测试

返回测试文本text替换结果

```
URL = http://127.0.0.1:1234/testReplaceRule
Method = POST
Body = { rule: [ReplaceRule], text: [String] }
```

#### 搜索在线书籍

若想获取对应的书籍的目录正文 请先**插入书籍**以启用缓存，如果试读后决定不添加到书籍，请**删除书籍**

```
URL = ws://127.0.0.1:1235/searchBook
Message = { key: [String] }
```

#### 插入书籍

请求BODY内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/Book.kt)。

```
URL = http://127.0.0.1:1234/saveBook
Method = POST
```

#### 删除书籍

```
URL = http://127.0.0.1:1234/deleteBook
Method = POST
```

#### 获取所有书籍

```
URL = http://127.0.0.1:1234/getBookshelf
Method = GET
```

获取APP内的所有书籍。

#### 获取书籍章节列表

```
URL = http://127.0.0.1:1234/getChapterList?url=xxx
Method = GET
```

获取指定图书的章节列表。

#### 获取书籍内容

```
URL = http://127.0.0.1:1234/getBookContent?url=xxx&index=1
Method = GET
```

获取指定图书的第`index`章节的文本内容。

#### 获取封面

```
URL = http://127.0.0.1:1234/cover?path=xxxxx
Method = GET
```

#### 获取正文图片

```
URL = http://127.0.0.1:1234/image?url=${bookUrl}&path=${picUrl}&width=${width}
Method = GET
```

#### 保存书籍进度

请求BODY内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/BookProgress.kt)。

```
URL = http://127.0.0.1:1234/saveBookProgress
Method = POST
```

### [Content Provider](/app/src/main/java/io/legado/app/api/ReaderProvider.kt)


* 需声明`io.legado.READ_WRITE`权限
* `providerHost`为`包名.readerProvider`, 如`io.legado.app.release.readerProvider`,不同包的地址不同,防止冲突安装失败
* 以下出现的`providerHost`请自行替换

#### 插入单个书源or订阅源

创建`Key="json"`的`ContentValues`，内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/BookSource.kt)

```
URL = content://providerHost/bookSource/insert
URL = content://providerHost/rssSource/insert
Method = insert
```

#### 插入多个书源or订阅源

创建`Key="json"`的`ContentValues`，内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/BookSource.kt)，**为数组格式**。

```
URL = content://providerHost/bookSources/insert
URL = content://providerHost/rssSources/insert
Method = insert
```

#### 获取书源or订阅源

获取指定URL对应的书源信息。  
用`Cursor.getString(0)`取出返回结果。

```
URL = content://providerHost/bookSource/query?url=xxx
URL = content://providerHost/rssSource/query?url=xxx
Method = query
```

#### 获取所有书源or订阅源

获取APP内的所有订阅源。  
用`Cursor.getString(0)`取出返回结果。

```
URL = content://providerHost/bookSources/query
URL = content://providerHost/rssSources/query
Method = query
```

#### 删除多个书源or订阅源

创建`Key="json"`的`ContentValues`，内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/BookSource.kt)，**为数组格式**。

```
URL = content://providerHost/bookSources/delete
URL = content://providerHost/rssSources/delete
Method = delete
```

#### 插入书籍

创建`Key="json"`的`ContentValues`，内容为`JSON`字符串，  
格式参考[这个文件](/app/src/main/java/io/legado/app/data/entities/Book.kt)。

```
URL = content://providerHost/book/insert
Method = insert
```

#### 获取所有书籍

获取APP内的所有书籍。  
用`Cursor.getString(0)`取出返回结果。

```
URL = content://providerHost/books/query
Method = query
```

#### 获取书籍章节列表

获取指定图书的章节列表。   
用`Cursor.getString(0)`取出返回结果。

```
URL = content://providerHost/book/chapter/query?url=xxx
Method = query
```

#### 获取书籍内容

获取指定图书的第`index`章节的文本内容。     
用`Cursor.getString(0)`取出返回结果。

```
URL = content://providerHost/book/content/query?url=xxx&index=1
Method = query
```

#### 获取封面

```
URL = content://providerHost/book/cover/query?path=xxxx
Method = query
```
#### Shengtu 生成插图接口（API v1）

以下接口通过 `ContentProvider` 调用。所有查询结果仍使用单列 `result` 返回 JSON，结构为
`{ "isSuccess": true, "data": ..., "errorMsg": "" }`。

**查询接口能力**

```
content://providerHost/api/info
Method = query
```

返回 `apiVersion` 和 `features`，当前版本为 1。当前能力包括 `generated-image-registry`、`inline-generated-images` 和 `semantic-chapter-content`。

**注册或更新生成图片**

创建 `Key="json"` 的 `ContentValues`，内容为：

```json
{
  "id": "image_001",
  "bookUrl": "book_url",
  "chapterIndex": 12,
  "chapterPosition": 1532,
  "imageUri": "content://companion.images/image_001",
  "width": 1024,
  "height": 768,
  "promptVersion": 1
}
```

```
content://providerHost/generatedImage/insert
Method = insert
```

`chapterPosition` 是 `format=semantic` 返回的标准正文 UTF-16 字符偏移，不是页码。`imageUri` 必须是伴生应用提供、可授权读取的 `content://` URI。宿主注册时会将图片复制到自己的私有持久化目录，后续绘制不依赖伴生应用持续运行或保留 URI 授权。相同 `id` 在同一本书同一章节内重复注册会更新记录；不能将已有 ID 改绑到其他书籍或章节。

**查询生成图片**

```
content://providerHost/generatedImages/query?bookUrl=xxx
content://providerHost/generatedImages/query?bookUrl=xxx&chapterIndex=12
Method = query
```

**删除生成图片**

```
content://providerHost/generatedImage/delete?id=image_001
Method = delete
```

当前 v1 已支持图片元数据注册、查询、删除，以及按语义锚点将图片插入正文并参与实际分页和绘制。图片字节由伴生应用的授权 `content://` URI 提供。按页数/章节的异步预分页任务接口仍在实现中。


**获取用于生成图片锚点的标准正文**

```
content://providerHost/book/content/query?url=xxx&index=12&format=semantic
Method = query
```

当 `format=semantic` 时，`data.semanticContent` 返回阅读器实际使用的标准正文字符串，`data.characterCount` 和段落范围也采用同一套 UTF-16 坐标。shengtu 应先读取该字段，再计算和提交 `chapterPosition`；不要直接用原始 HTML/书源文本的字符串偏移代替。


**查询/请求章节真实分页**

```
content://providerHost/book/pagination/query?url=xxx&index=12
content://providerHost/book/pagination/query?url=xxx&index=12&request=true
Method = query
```

- `status=ready`：返回 `pageStarts`、`contentEnd` 和 `generation`。
- `status=pending`：章节在当前阅读会话的预取范围内，宿主正在准备分页；稍后重复查询。
- `status=unavailable`：书籍不是当前打开的书，或章节不在当前阅读会话的预取范围内。
- `request=true`：请求宿主准备该章节，不会改变当前阅读位置。

`pageStarts` 是真实分页的每页 UTF-16 原文起始位置。预生成按页数时，先查询它，再用 `semanticContent` 切出目标页覆盖的原文范围。图片插入会改变分页，因此注册图片后应重新查询分页快照。
