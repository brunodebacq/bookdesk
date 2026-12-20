package com.bookdesk.app.ui.preview

import com.bookdesk.app.domain.model.BetaReadFeedback
import com.bookdesk.app.domain.model.Book
import com.bookdesk.app.domain.model.BookFormat
import com.bookdesk.app.domain.model.BookSourceType
import com.bookdesk.app.domain.model.FeedbackCategory
import com.bookdesk.app.domain.model.InstagramMetricSnapshot
import com.bookdesk.app.domain.model.InstagramPostCandidate
import com.bookdesk.app.domain.model.Platform
import com.bookdesk.app.domain.model.PlatformCategory
import com.bookdesk.app.domain.model.ReviewPlatformStatus
import com.bookdesk.app.domain.model.WorkflowStatus
import java.time.Instant
import java.time.LocalDate

/**
 * Rijke Nederlandse dummy- en seeddata voor zowel Compose @Preview-functies
 * als initiële eerste-start vulling van de lokale Room-database.
 */
object PreviewSeedData {

    val platforms = listOf(
        Platform(
            id = "plat-instagram",
            name = "Instagram",
            category = PlatformCategory.SOCIAL_MEDIA,
            baseUrl = "https://instagram.com",
            colorHex = "#D62976",
            isActive = true,
            isDefaultSelected = true,
            sortOrder = 1
        ),
        Platform(
            id = "plat-goodreads",
            name = "Goodreads",
            category = PlatformCategory.BOOK_COMMUNITY,
            baseUrl = "https://goodreads.com",
            colorHex = "#754F38",
            isActive = true,
            isDefaultSelected = true,
            sortOrder = 2
        ),
        Platform(
            id = "plat-hebban",
            name = "Hebban",
            category = PlatformCategory.BOOK_COMMUNITY,
            baseUrl = "https://hebban.nl",
            colorHex = "#E05A3F",
            isActive = true,
            isDefaultSelected = true,
            sortOrder = 3
        ),
        Platform(
            id = "plat-standaard",
            name = "Standaard Boekhandel",
            category = PlatformCategory.BOOKSTORE,
            baseUrl = "https://standaardboekhandel.be",
            colorHex = "#1E4E79",
            isActive = true,
            isDefaultSelected = false,
            sortOrder = 4
        ),
        Platform(
            id = "plat-blog",
            name = "Eigen Boekenblog",
            category = PlatformCategory.BLOG,
            baseUrl = "https://mijnboekenplank.be",
            colorHex = "#234A38",
            isActive = true,
            isDefaultSelected = false,
            sortOrder = 5
        )
    )

    val primaryReadingBook = Book(
        id = "book-primary-1",
        isbn = "9789024598748",
        title = "De Zeven Stiltes van Antwerpen",
        authors = listOf("Lize Spit"),
        publisher = "Das Mag",
        genre = "Literaire Fictie",
        pageCount = 368,
        currentPage = 236,
        coverAccentHex = "#234A38",
        format = BookFormat.HARDCOVER,
        sourceType = BookSourceType.ARC,
        isConfidential = false,
        workflowStatus = WorkflowStatus.READING,
        isPrimaryRead = true,
        dateReceived = LocalDate.of(2026, 12, 2),
        dateStarted = LocalDate.of(2026, 12, 12),
        publicationDate = LocalDate.of(2027, 1, 14),
        reviewDeadline = LocalDate.of(2027, 1, 14),
        notes = "Prachtige atmosferische opbouw in deel II. Quote op p. 184 bewaren voor carrousel-slide op Instagram!"
    )

    val betaReadManuscript = Book(
        id = "book-beta-2",
        isbn = null,
        title = "Koper & Nevel (Concept v2)",
        authors = listOf("Jeroen Olyslaegers"),
        publisher = "De Bezige Bij",
        genre = "Historische Roman",
        pageCount = 412,
        wordCount = 118500,
        currentPage = 178,
        coverAccentHex = "#8E2A3A",
        format = BookFormat.MANUSCRIPT,
        sourceType = BookSourceType.BETA_READ,
        isConfidential = true,
        authorContact = "jeroen.redactie@bezigebij.nl",
        workflowStatus = WorkflowStatus.READING,
        isPrimaryRead = false,
        dateReceived = LocalDate.of(2026, 12, 8),
        dateStarted = LocalDate.of(2026, 12, 15),
        reviewDeadline = LocalDate.of(2027, 1, 5),
        notes = "Focus op historische continuïteit in hoofdstuk 4-9 en spreektaal van het hoofdpersonage."
    )

    val secondaryAudiobook = Book(
        id = "book-sec-3",
        isbn = "9789403188423",
        title = "Zout op mijn huid & andere essays",
        authors = listOf("Griet Op de Beeck"),
        publisher = "Prometheus",
        genre = "Non-fictie / Essays",
        pageCount = 224,
        currentPage = 94,
        coverAccentHex = "#8C6828",
        format = BookFormat.AUDIOBOOK,
        sourceType = BookSourceType.PURCHASE,
        workflowStatus = WorkflowStatus.READING,
        isPrimaryRead = false,
        dateStarted = LocalDate.of(2026, 12, 10)
    )

    val queueBook1 = Book(
        id = "book-queue-1",
        isbn = "9789021468129",
        title = "Het Lied van de Kade",
        authors = listOf("Stefan Hertmans"),
        publisher = "De Bezige Bij",
        genre = "Historische Roman",
        pageCount = 312,
        currentPage = 312,
        rating = 4.5f,
        coverAccentHex = "#C45C3E",
        format = BookFormat.HARDCOVER,
        sourceType = BookSourceType.REVIEW_COPY,
        workflowStatus = WorkflowStatus.REVIEW_QUEUE,
        dateReceived = LocalDate.of(2026, 11, 20),
        dateFinished = LocalDate.of(2026, 12, 16),
        reviewDeadline = LocalDate.of(2026, 12, 24),
        notes = "Rijke beeldspraak, traag middenstuk maar verpletterende finale. 4.5 sterren!"
    )

    val queueBook2 = Book(
        id = "book-queue-2",
        isbn = "9789044548921",
        title = "Nachtbloesem",
        authors = listOf("Hanna Bervoets"),
        publisher = "Pluim",
        genre = "Psychologische Thriller",
        pageCount = 276,
        currentPage = 276,
        rating = 4.0f,
        coverAccentHex = "#344E68",
        format = BookFormat.PAPERBACK,
        sourceType = BookSourceType.ARC,
        workflowStatus = WorkflowStatus.REVIEW_QUEUE,
        dateReceived = LocalDate.of(2026, 11, 29),
        dateFinished = LocalDate.of(2026, 12, 18),
        reviewDeadline = LocalDate.of(2026, 12, 29),
        notes = "Scherpe maatschappijkritiek, leest als een trein. Perfect voor een Bookstagram Reel."
    )

    val queueBetaFinished = Book(
        id = "book-queue-beta",
        isbn = null,
        title = "Schaduw over de Schelde (Draft)",
        authors = listOf("Annelies Verbeke"),
        publisher = "In eigen beheer / De Geus",
        genre = "Literaire Thriller",
        pageCount = 295,
        currentPage = 295,
        coverAccentHex = "#6E354B",
        format = BookFormat.MANUSCRIPT,
        sourceType = BookSourceType.BETA_READ,
        isConfidential = true,
        authorContact = "annelies@auteurspost.be",
        workflowStatus = WorkflowStatus.BETA_FEEDBACK,
        dateReceived = LocalDate.of(2026, 11, 25),
        dateFinished = LocalDate.of(2026, 12, 19),
        reviewDeadline = LocalDate.of(2026, 12, 23),
        notes = "Alle opmerkingen verzameld — klaar om als Markdown-rapport te exporteren voor Annelies."
    )

    val expectedBook = Book(
        id = "book-expected-1",
        isbn = "9789029551106",
        title = "Winterlicht in Oostende",
        authors = listOf("Tom Lanoye"),
        publisher = "Prometheus",
        genre = "Literaire Fictie",
        pageCount = 340,
        coverAccentHex = "#2A5B6C",
        format = BookFormat.HARDCOVER,
        sourceType = BookSourceType.ARC,
        workflowStatus = WorkflowStatus.EXPECTED,
        publicationDate = LocalDate.of(2027, 2, 10)
    )

    val tbrBook = Book(
        id = "book-tbr-1",
        isbn = "9789023487654",
        title = "De Botanische Bibliotheek",
        authors = listOf("Charlotte Van den Broeck"),
        publisher = "De Arbeiderspers",
        genre = "Literaire Non-fictie",
        pageCount = 256,
        coverAccentHex = "#2E6B47",
        format = BookFormat.PAPERBACK,
        sourceType = BookSourceType.REVIEW_COPY,
        workflowStatus = WorkflowStatus.RECEIVED_TBR,
        dateReceived = LocalDate.of(2026, 12, 14)
    )

    val publishedBook1 = Book(
        id = "book-pub-1",
        isbn = "9789021435619",
        title = "Al het blauw van de hemel",
        authors = listOf("Mélissa Da Costa"),
        publisher = "Manteau",
        genre = "Literaire Fictie",
        pageCount = 656,
        currentPage = 656,
        rating = 5.0f,
        coverAccentHex = "#3A6B88",
        format = BookFormat.PAPERBACK,
        sourceType = BookSourceType.REVIEW_COPY,
        workflowStatus = WorkflowStatus.PUBLISHED,
        dateReceived = LocalDate.of(2026, 10, 4),
        dateFinished = LocalDate.of(2026, 11, 2),
        datePublished = LocalDate.of(2026, 11, 6),
        notes = "Onvergetelijke roadtrip door de Pyreneeën. Hoogste aantal saves op Instagram dit najaar!"
    )

    val wishlistBook1 = Book(
        id = "book-wish-1",
        isbn = "9789026364129",
        title = "De Kaart van Vergeten Steden",
        authors = listOf("Ilja Leonard Pfeijffer"),
        publisher = "De Arbeiderspers",
        genre = "Historische Roman",
        pageCount = 480,
        coverAccentHex = "#7A542E",
        format = BookFormat.HARDCOVER,
        sourceType = BookSourceType.PURCHASE,
        workflowStatus = WorkflowStatus.WISHLIST,
        msTodoTaskId = "AAMkADU3M2Y5-todo-sync-001"
    )

    val wishlistBook2 = Book(
        id = "book-wish-2",
        isbn = "9789463812092",
        title = "Brief aan de Nachtwaker",
        authors = listOf("Connie Palmen"),
        publisher = "Prometheus",
        genre = "Literaire Fictie",
        pageCount = 240,
        coverAccentHex = "#4C3B63",
        format = BookFormat.HARDCOVER,
        sourceType = BookSourceType.REVIEW_COPY,
        workflowStatus = WorkflowStatus.WISHLIST,
        msTodoTaskId = "AAMkADU3M2Y5-todo-sync-002"
    )

    val allBooks = listOf(
        primaryReadingBook,
        betaReadManuscript,
        secondaryAudiobook,
        queueBook1,
        queueBook2,
        queueBetaFinished,
        tbrBook,
        expectedBook,
        publishedBook1,
        wishlistBook1,
        wishlistBook2
    )

    val betaFeedbackSamples = listOf(
        BetaReadFeedback(
            id = "fb-1",
            bookId = betaReadManuscript.id,
            category = FeedbackCategory.PLOT_CONTINUITY,
            chapterOrPage = "Hfdst. 3, p. 48",
            comment = "Hier draagt Clara haar zilveren medaillon, terwijl ze het in hoofdstuk 1 op de kade verloren was.",
            isResolved = false
        ),
        BetaReadFeedback(
            id = "fb-2",
            bookId = betaReadManuscript.id,
            category = FeedbackCategory.PACING_STYLE,
            chapterOrPage = "Hfdst. 6, p. 112-119",
            comment = "De dialoog in de drukkerij voelt iets te uitleggerig; inkorten met ~1,5 pagina houdt de spanning strakker.",
            isResolved = false
        ),
        BetaReadFeedback(
            id = "fb-3",
            bookId = betaReadManuscript.id,
            category = FeedbackCategory.TYPO_GRAMMAR,
            chapterOrPage = "Hfdst. 7, p. 143",
            comment = "Tikfout in alinea 2: 'onmiddelijk' -> 'onmiddellijk'.",
            isResolved = true
        ),
        BetaReadFeedback(
            id = "fb-4",
            bookId = queueBetaFinished.id,
            category = FeedbackCategory.CHARACTER,
            chapterOrPage = "Hfdst. 14, p. 210",
            comment = "De ommezwaai van inspecteur De Vries komt erg plotseling; één extra scène vooraf helpt zijn motivatie.",
            isResolved = false
        )
    )

    val reviewPlatformStatuses = listOf(
        ReviewPlatformStatus(
            id = "rps-1",
            bookId = queueBook1.id,
            platformId = "plat-goodreads",
            isPosted = true,
            postUrl = "https://goodreads.com/review/show/918273",
            postedAt = Instant.now()
        ),
        ReviewPlatformStatus(
            id = "rps-2",
            bookId = queueBook1.id,
            platformId = "plat-hebban",
            isPosted = true,
            postUrl = "https://hebban.nl/recensie/het-lied-van-de-kade",
            postedAt = Instant.now()
        ),
        ReviewPlatformStatus(
            id = "rps-3",
            bookId = queueBook1.id,
            platformId = "plat-instagram",
            isPosted = false
        ),
        ReviewPlatformStatus(
            id = "rps-4",
            bookId = queueBook1.id,
            platformId = "plat-standaard",
            isPosted = false
        ),
        ReviewPlatformStatus(
            id = "rps-5",
            bookId = publishedBook1.id,
            platformId = "plat-instagram",
            isPosted = true,
            postUrl = "https://instagram.com/p/DD9xBookDesk/",
            externalMediaId = "1798432194821",
            externalMediaCaption = "5 sterren voor Al het blauw van de hemel — bewaar deze tip!",
            likesCount = 642,
            commentsCount = 78,
            savesCount = 214,
            sharesCount = 39,
            postedAt = Instant.now()
        ),
        ReviewPlatformStatus(
            id = "rps-6",
            bookId = publishedBook1.id,
            platformId = "plat-goodreads",
            isPosted = true,
            postedAt = Instant.now()
        ),
        ReviewPlatformStatus(
            id = "rps-7",
            bookId = publishedBook1.id,
            platformId = "plat-hebban",
            isPosted = true,
            postedAt = Instant.now()
        )
    )

    val instagramSnapshots = listOf(
        InstagramMetricSnapshot(snapshotDate = LocalDate.of(2026, 7, 20), followersCount = 3680, mediaCount = 198, engagementRate = 5.1f),
        InstagramMetricSnapshot(snapshotDate = LocalDate.of(2026, 8, 20), followersCount = 3815, mediaCount = 205, engagementRate = 5.4f),
        InstagramMetricSnapshot(snapshotDate = LocalDate.of(2026, 9, 20), followersCount = 3940, mediaCount = 212, engagementRate = 5.6f),
        InstagramMetricSnapshot(snapshotDate = LocalDate.of(2026, 10, 20), followersCount = 4110, mediaCount = 219, engagementRate = 6.2f),
        InstagramMetricSnapshot(snapshotDate = LocalDate.of(2026, 11, 20), followersCount = 4295, mediaCount = 227, engagementRate = 6.5f),
        InstagramMetricSnapshot(snapshotDate = LocalDate.of(2026, 12, 20), followersCount = 4482, mediaCount = 234, reach24h = 2840, profileViews24h = 192, engagementRate = 6.8f)
    )

    val recentInstagramPosts = listOf(
        InstagramPostCandidate(
            mediaId = "1801294821901",
            permalink = "https://instagram.com/p/BookDeskKade/",
            captionPreview = "Recensie: Het Lied van de Kade — Stefan Hertmans op zijn best (4,5★)",
            publishedDate = LocalDate.of(2026, 12, 20),
            likesCount = 418,
            commentsCount = 52,
            savesCount = 149
        ),
        InstagramPostCandidate(
            mediaId = "1801184710023",
            permalink = "https://instagram.com/p/BookDeskNacht/",
            captionPreview = "Reel: 3 psychologische thrillers voor donkere winteravonden",
            publishedDate = LocalDate.of(2026, 12, 18),
            likesCount = 539,
            commentsCount = 64,
            savesCount = 196
        ),
        InstagramPostCandidate(
            mediaId = "1798432194821",
            permalink = "https://instagram.com/p/DD9xBookDesk/",
            captionPreview = "5 sterren voor Al het blauw van de hemel — bewaar deze tip!",
            publishedDate = LocalDate.of(2026, 11, 6),
            likesCount = 642,
            commentsCount = 78,
            savesCount = 214
        )
    )
}
