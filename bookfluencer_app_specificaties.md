# Product Requirements Document (PRD): BookDesk (Bookfluencer Companion App)

**Platform:** Android (Native / Kotlin / Jetpack Compose aanbevolen) & PWA

**Doelgroep:** Bookfluencers, boekbloggers, BookTokkers, Bookstagrammers en Proeflezers (Beta Readers)

**Versie:** 1.5.0

**Taal:** Nederlands

## 1. Overzicht & Visie (Human Readable)

De **Bookfluencer Companion App** is een gespecialiseerde Android-applicatie ontworpen om de volledige workflow van een boekrecensent en proeflezer te beheren: van het aanvragen en ontvangen van boeken (ARCs, recensie-exemplaren, eigen aankopen en **manuscripten in aanmaak / beta reads**) tot het lezen, **corrigeren/feedback geven aan auteurs**, schrijven van recensies en het publiceren op diverse platformen, boekhandels, social media of blogs. Daarnaast biedt de app diepgaande statistieken, een **uitgebreide Instagram-koppeling** (aangezien Instagram het primaire kanaal is) en een naadloze 2-wegs synchronisatie met een bestaande Microsoft To Do-wishlist.

## 2. Kernfeatures & Functionele Beschrijving

### 2.1 Boekbeheer & Invoer (Ontvangen, Verwacht & Manuscripten)

Gebruikers kunnen boeken toevoegen aan hun bibliotheek met de status `Verwacht` (aangevraagd/pre-order) of `Ontvangen` (fysiek of digitaal in bezit).

* **ISBN Scanner:** Geïntegreerde camerascan (bijv. via Google ML Kit Barcode Scanning) voor het razendsnel scannen van EAN-13/ISBN-barcodes op fysieke boeken.
* **Open Database Zoekfunctie:** Zoeken op trefwoord, ISBN of titel via open API's zoals **Google Books API** en **Open Library API** om metadata (cover, samenvatting, pagina-aantal, auteur, uitgeverij, verschijningsdatum) automatisch op te halen.
* **Manuele Invoer (inclusief Manuscripten zonder ISBN):** Volledig formulier om boeken of manuscripten handmatig toe te voegen of opgehaalde metadata te corrigeren:
  * Titel (of werktitel), Auteur(s), Uitgeverij / In eigen beheer, Imprint, ISBN (optioneel voor manuscripten), Pagina's / Woordenaantal, Genre.
  * Formaat: `Paperback`, `Hardcover`, `E-book`, `Audiobook`, of `Manuscript` (PDF/Word/ePub-concept).
  * Type: `Recensie-exemplaar`, `ARC`, `Proeflees-exemplaar (Beta Read)`, `Aankoop`, `Cadeau`, `Bibliotheek`.
  * Ontvangstdatum & optionele **Auteur-contactgegevens** (e-mail/social handle) en **Geheimhoudingsstatus (NDA/Embargo)** voor werken in aanmaak.

### 2.2 Bookfluencer Workflow & Leesstatus

De app begeleidt het boek door een strakke status-pipeline:

1. **`Wishlist`** *(Gesynchroniseerd met Microsoft To Do)*
2. **`Verwacht`** *(Onderweg van uitgeverij, pre-order of toegezegd manuscript)*
3. **`Ontvangen / TBR`** *(To Be Read - klaar om gelezen te worden)*
4. **`Aan het lezen`** *(Actieve leesfase)*
5. **`Feedback / Correctie`** *(Specifiek voor proeflees-exemplaren: notities bundelen en terugsturen naar auteur)*
6. **`Wachtrij Recensie`** *(Uitgelezen, wachtend op het schrijven van de openbare recensie)*
7. **`Recensie Klaar / Gepland`** *(Geschreven, wachtend op publicatiedatum)*
8. **`Gepubliceerd`** *(Recensie is online geplaatst)*
9. **`Afgerond (Intern)`** *(Feedback aan auteur is geleverd; er wordt geen openbare recensie geplaatst)*

* **Focus op 1 Primair Boek & Selectie vanuit Bibliotheek:** Op het startscherm (Dashboard) staat één boek als *Primair Huidig Boek* uitgelicht met een grote cover (of standaard manuscript-badge), voortgangsbalk (pagina's/percentage) en snelle acties.
  * **Lege staat op het Dashboard:** Wanneer er geen primair focusboek actief is (bijv. nadat het vorige boek naar de recensiewachtrij is verplaatst), toont het Dashboard een lege focuskaart met twee directe acties: **"Kies uit Bibliotheek (TBR)"** (opent een keuzelijst/Bottom Sheet met aanwezige boeken op de TBR-plank of navigeert naar de Bibliotheek) en **"Nieuw boek toevoegen / scannen"**.
  * **Starten vanuit de Bibliotheek & Boekdetails:** Vanuit de *Bibliotheek* (bijv. boeken met status `Ontvangen / TBR` of `Aan het lezen`) én op de *Boekdetailpagina* kan de gebruiker elk gewenst boek met één tik instellen via de actie **"Start als primair focusboek"** (zet automatisch `workflow_status = READING` en `is_primary_read = true`, en zet een eventueel vorig primair boek op secundair).
* **Meerdere Boeken Tegelijk (Buddy Reads / Tussendoortjes / Manuscripten):** De gebruiker kan meerdere boeken tegelijk op `Aan het lezen` hebben staan. Deze worden als secundaire kaarten onder het primaire boek getoond. Met één tik kan een secundair boek worden gepromoveerd tot primair boek.
* **Proeflezen & Corrigeren (Beta Read / Auteur-opdracht):**
  * Bij boeken van het type `Proeflees-exemplaar` (manuscripten in aanmaak) kan de gebruiker tijdens het lezen **gestructureerde correctienotities** aanmaken, gecategoriseerd op *Spelling/Taalfout*, *Plot/Continuïteit*, *Personages*, *Tempo/Stijl* of *Algemene opmerking*, inclusief pagina- of hoofdstuknummer.
  * Bijhouden van de **status van de feedback** (`Openstaand`, `Opgestuurd naar auteur`, `Besproken/Afgerond`).
  * **Geheimhouding / Embargo:** Duidelijke visuele indicator op het boek dat het om een vertrouwelijk werk in aanmaak gaat (niet openbaar delen op social media vóór release).
  * Eenvoudig exporteren van de verzamelde feedbacknotities (als Markdown/Tekst/CSV) om per e-mail naar de auteur te sturen.
  * Optionele doorstroom: Na het opsturen van de feedback kan het boek worden verplaatst naar `Afgerond (Intern)` of (indien gewenst bij release) naar de `Wachtrij Recensie`.
* **Recensie Wachtrij & Publicatie:** Zodra een regulier boek op 100% wordt gezet, verplaatst het automatisch naar de *Wachtrij Recensie*. Hier kan de gebruiker:
  * Een deadline of embargodatum instellen.
  * Korte notities, quotes en een sterrenbeoordeling (1-5 sterren, inclusief halve sterren) opslaan.
  * **Publicatie per Platform:** Aanduiden op welke platformen de recensie is geplaatst (bijv. Goodreads, Hebban, Standaard Boekhandel, Bol.com, Instagram, TikTok, eigen blog), optioneel voorzien van een directe link naar de post/recensie en de publicatiedatum.

### 2.3 Dynamisch Platformbeheer (CRUD)

Omdat elke bookfluencer op andere kanalen en webshops publiceert, zijn de publicatieplatformen niet hardgecodeerd maar volledig beheerbaar door de gebruiker:

* **Standaard Vooringesteld (Seed Data):** Bij eerste gebruik staan veelgebruikte platformen klaar (zoals *Goodreads, Hebban, Standaard Boekhandel, StoryGraph, Instagram, TikTok, Eigen Blog*).
* **Toevoegen:** Gebruikers kunnen nieuwe platformen aanmaken (bijv. *Bol.com, YouTube, Bruna, Substack*) met naam, categorie (Social Media, Boekengemeenschap, Boekhandel/Webshop, Blog) en optioneel een icoon of kleurcode.
* **Wijzigen:** Bestaande platformen kunnen worden hernoemd, van categorie worden veranderd of tijdelijk op inactief worden gezet (archiveren).
* **Verwijderen:** Ongebruikte platformen kunnen worden verwijderd. Wanneer een platform al gekoppeld is aan gepubliceerde recensies, krijgt de gebruiker een waarschuwing met de optie om het platform te *archiveren* (zodat de historische statistieken behouden blijven).

### 2.4 Instagram Integratie & Social Media Analytics (Primair Kanaal)

Omdat Instagram het belangrijkste kanaal is voor de bookfluencer, biedt de app een diepe integratie via de **Instagram Graph API** (vereist een Instagram Creator of Business account gekoppeld aan een Facebook-pagina):

* **Authenticatie & Accountkoppeling:** Veilige OAuth 2.0 login via Meta om accountgegevens en inzichten op te halen (read-only voor statistieken).
* **Automatische Snapshot Synchronisatie:** De app slaat periodiek (dagelijks of bij openen van de app) een snapshot op van de Instagram-kerncijfers zodat de evolutie door de tijd heen zichtbaar blijft:
  * Huidig aantal volgers (`followers_count`)
  * Netto groei / afname per dag, week, maand en jaar
  * Bereik (`reach`) en profielweergaven (indien beschikbaar via Insights API)
  * Totaal aantal posts en gemiddelde engagement rate
* **Koppeling Boekrecensie ↔ Instagram Post:**
  * Bij het markeren van een boek als gepubliceerd op Instagram, kan de gebruiker de specifieke Instagram-post of Reel selecteren uit een lijst met recente posts (opgehaald via de API).
  * De app toont vervolgens per boekrecensie hoeveel *likes*, *reacties*, *saves* (opgeslagen) en *shares* de post heeft opgeleverd.
* **Evolutiegrafieken & Correlatie:**
  * Lijngrafiek met de groei van het aantal volgers over tijd.
  * Correlatie-inzichten: *"Welke genres, auteurs of uitgeverijen zorgen voor de meeste likes, saves of nieuwe volgers op Instagram?"*
* **Mijlpalen:** Optionele viering/melding bij het behalen van mijlpalen (bijv. 1.000, 2.500, 5.000, 10.000 volgers).

### 2.5 Statistieken & Analytics

Een visueel dashboard dat inzicht geeft in de prestaties en leesgewoonten van de bookfluencer:

* **Kerncijfers (KPI's):**
  * Totaal aantal ontvangen boeken
  * Totaal aantal gelezen boeken
  * Totaal aantal gerecenseerde & gepubliceerde boeken
  * **Totaal aantal proefgelezen / gecorrigeerde manuscripten** (en aantal verstuurde feedback-rapporten)
  * *Recensie-ratio:* Percentage ontvangen recensie-exemplaren dat daadwerkelijk is gelezen en gepubliceerd.
  * **Instagram KPI's:** Huidig volgersaantal + groeipercentage t.o.v. vorige maand.
* **Filters & Groeperingen:**
  * Per **Jaar** en **Maand** (inclusief jaar-op-jaar vergelijking)
  * Per **Auteur** (meest gelezen auteurs, gemiddelde score per auteur, proeflees-samenwerkingen)
  * Per **Uitgeverij** (aantal ontvangen boeken vs. aantal gepubliceerde recensies per uitgeverij)
  * Per **Platform** (hoeveel recensies zijn er gepubliceerd op Goodreads, Hebban, Standaard Boekhandel, etc.)
  * Per **Genre**, **Formaat** en **Type** (Recensie-exemplaar vs. Proeflees-exemplaar)

### 2.6 Wishlist & 2-Wegs Synchronisatie (Microsoft To Do)

* **Authenticatie:** OAuth 2.0 koppeling via Microsoft Identity Platform (Microsoft Graph API).
* **Lijstselectie:** De gebruiker kiest in de instellingen welke Microsoft To Do-lijst fungeert als de *Book Wishlist*.
* **2-Wegs Sync Logica:**
  * *Microsoft To Do → App:* Nieuwe taken toegevoegd in To Do verschijnen automatisch in de app onder `Wishlist`.
  * *App → Microsoft To Do:* Boeken die in de app aan de wishlist worden toegevoegd, worden als taak aangemaakt in To Do.
  * *Statuswijziging:* Wanneer een boek in de app wordt verplaatst van `Wishlist` naar `Verwacht` of `Ontvangen`, wordt de bijbehorende taak in Microsoft To Do automatisch als **voltooid** gemarkeerd.
  * *Conflict Resolution:* *Last-Write-Wins* principe op basis van de `lastModifiedDateTime` timestamp van de Microsoft Graph API.

## 3. Machine-Readable Specification (YAML / Schema)

Onderstaande specificatie is geformatteerd om direct geparsed te worden door code-generators, AI-assistenten of projectmanagementtools.

```yaml
app_specification:
  name: "Bookfluencer Companion"
  version: "1.3.0"
  platform: "Android"
  min_sdk: 26
  architecture: "MVVM + Clean Architecture"
  offline_first: true

  integrations:
    isbn_scanner:
      provider: "Google ML Kit Barcode Scanning"
      supported_formats: ["EAN_13", "ISBN_10", "ISBN_13"]
    book_databases:
      - name: "Google Books API"
        priority: 1
      - name: "Open Library API"
        priority: 2
    microsoft_todo_sync:
      protocol: "Microsoft Graph API v1.0"
      auth: "OAuth 2.0 (MSAL)"
      scopes: ["Tasks.ReadWrite", "User.Read"]
      sync_direction: "bidirectional"
      conflict_resolution: "last_write_wins"
      trigger_events:
        - "on_app_open"
        - "periodic_background_work_manager_15m"
        - "on_manual_pull_to_refresh"
    instagram_sync:
      protocol: "Instagram Graph API (Meta)"
      auth: "OAuth 2.0 (Facebook Login for Business)"
      account_requirement: "Creator or Business account"
      scopes: ["instagram_basic", "instagram_manage_insights", "pages_show_list"]
      sync_direction: "read_only_pull"
      trigger_events:
        - "daily_background_work_manager"
        - "on_manual_refresh_dashboard"

  data_models:
    Book:
      fields:
        id: { type: "UUID", primary_key: true }
        isbn: { type: "String", nullable: true, indexed: true }
        title: { type: "String", required: true }
        authors: { type: "List<String>", required: true }
        publisher: { type: "String", nullable: true, indexed: true }
        page_count: { type: "Integer", nullable: true }
        word_count: { type: "Integer", nullable: true }
        cover_url: { type: "String", nullable: true }
        genre: { type: "String", nullable: true }
        format: { type: "Enum", values: ["PAPERBACK", "HARDCOVER", "EBOOK", "AUDIOBOOK", "MANUSCRIPT"] }
        source_type: { type: "Enum", values: ["ARC", "REVIEW_COPY", "BETA_READ", "PURCHASE", "GIFT", "LIBRARY"] }
        is_confidential: { type: "Boolean", default: false }
        author_contact: { type: "String", nullable: true }
        workflow_status:
          type: "Enum"
          values:
            - "WISHLIST"
            - "EXPECTED"
            - "RECEIVED_TBR"
            - "READING"
            - "BETA_FEEDBACK"
            - "REVIEW_QUEUE"
            - "REVIEW_SCHEDULED"
            - "PUBLISHED"
            - "COMPLETED_INTERNAL"
        is_primary_read: { type: "Boolean", default: false }
        current_page: { type: "Integer", default: 0 }
        rating: { type: "Float", min: 0.5, max: 5.0, nullable: true }
        date_received: { type: "LocalDate", nullable: true }
        date_started: { type: "LocalDate", nullable: true }
        date_finished: { type: "LocalDate", nullable: true }
        feedback_sent_at: { type: "LocalDate", nullable: true }
        review_deadline: { type: "LocalDate", nullable: true }
        date_published: { type: "LocalDate", nullable: true }
        notes: { type: "String", nullable: true }
        ms_todo_task_id: { type: "String", nullable: true, unique: true }
        last_modified_at: { type: "Instant", required: true }

    BetaReadFeedback:
      fields:
        id: { type: "UUID", primary_key: true }
        book_id: { type: "UUID", foreign_key: "Book.id", on_delete: "CASCADE" }
        category:
          type: "Enum"
          values: ["TYPO_GRAMMAR", "PLOT_CONTINUITY", "CHARACTER", "PACING_STYLE", "GENERAL"]
        location_reference: { type: "String", nullable: true }
        comment: { type: "String", required: true }
        is_resolved: { type: "Boolean", default: false }
        created_at: { type: "Instant", required: true }

    Platform:
      fields:
        id: { type: "UUID", primary_key: true }
        name: { type: "String", required: true, unique: true }
        category: { type: "Enum", values: ["SOCIAL_MEDIA", "BOOK_COMMUNITY", "BOOKSTORE", "BLOG", "OTHER"] }
        base_url: { type: "String", nullable: true }
        icon_name: { type: "String", nullable: true }
        color_hex: { type: "String", nullable: true }
        is_active: { type: "Boolean", default: true }
        is_default_selected: { type: "Boolean", default: false }
        sort_order: { type: "Integer", default: 0 }
      default_seed:
        - { name: "Instagram", category: "SOCIAL_MEDIA", is_default_selected: true }
        - { name: "Goodreads", category: "BOOK_COMMUNITY" }
        - { name: "Hebban", category: "BOOK_COMMUNITY" }
        - { name: "Standaard Boekhandel", category: "BOOKSTORE" }
        - { name: "StoryGraph", category: "BOOK_COMMUNITY" }
        - { name: "TikTok", category: "SOCIAL_MEDIA" }
        - { name: "Eigen Blog", category: "BLOG" }

    ReviewPlatformStatus:
      fields:
        id: { type: "UUID", primary_key: true }
        book_id: { type: "UUID", foreign_key: "Book.id", on_delete: "CASCADE" }
        platform_id: { type: "UUID", foreign_key: "Platform.id", on_delete: "RESTRICT" }
        is_posted: { type: "Boolean", default: false }
        post_url: { type: "String", nullable: true }
        external_media_id: { type: "String", nullable: true } # e.g. Instagram Media ID
        likes_count: { type: "Integer", nullable: true }
        comments_count: { type: "Integer", nullable: true }
        saves_count: { type: "Integer", nullable: true }
        shares_count: { type: "Integer", nullable: true }
        posted_at: { type: "Instant", nullable: true }

    InstagramMetricSnapshot:
      fields:
        id: { type: "UUID", primary_key: true }
        snapshot_date: { type: "LocalDate", required: true, unique: true }
        followers_count: { type: "Integer", required: true }
        follows_count: { type: "Integer", nullable: true }
        media_count: { type: "Integer", required: true }
        reach_24h: { type: "Integer", nullable: true }
        profile_views_24h: { type: "Integer", nullable: true }
        engagement_rate: { type: "Float", nullable: true }

  features:
    - id: "FEAT-01"
      name: "Add Book or Manuscript"
      methods: ["isbn_camera_scan", "open_database_search", "manual_entry"]
      allowed_initial_statuses: ["WISHLIST", "EXPECTED", "RECEIVED_TBR"]

    - id: "FEAT-02"
      name: "Reading Focus Mode"
      rules:
        - "Only one Book may have is_primary_read = true while workflow_status = 'READING'."
        - "Multiple Books may have workflow_status = 'READING' simultaneously."
        - "Setting a new Book as is_primary_read automatically sets workflow_status = 'READING', date_started = today (if null), and sets the previous primary Book's is_primary_read to false."
        - "When no primary Book is active on the Dashboard, provide a direct picker to select an existing Book from the Library (RECEIVED_TBR / READING / EXPECTED) as primary focus book, in addition to adding/scanning a new Book."
        - "Library items (in RECEIVED_TBR or secondary READING) and Book Detail view expose a one-tap action to set/promote that Book as the primary focus book."

    - id: "FEAT-03"
      name: "Review Queue Automation"
      rules:
        - "When current_page == page_count and source_type != 'BETA_READ', prompt user to move workflow_status to 'REVIEW_QUEUE'."
        - "Sort REVIEW_QUEUE by review_deadline ASC (nulls last), then date_finished ASC."

    - id: "FEAT-04"
      name: "Statistics Engine"
      metrics:
        - "count(received)"
        - "count(read)"
        - "count(reviewed)"
        - "count(beta_reads_completed)"
        - "ratio(reviewed / received_review_copies)"
        - "instagram_follower_growth(period)"
        - "avg_instagram_engagement_by_genre"
      group_by_dimensions:
        - "year"
        - "month"
        - "author"
        - "publisher"
        - "platform"
        - "genre"
        - "source_type"

    - id: "FEAT-05"
      name: "Microsoft To Do 2-Way Sync"
      mappings:
        ms_task_title: "Book.title + ' - ' + Book.authors.join(', ')"
        ms_task_status_completed: "Book.workflow_status != 'WISHLIST'"
        ms_task_body: "Book.notes"

    - id: "FEAT-06"
      name: "Platform Management (CRUD)"
      operations: ["create", "read", "update", "delete_or_archive"]
      rules:
        - "Users can mark reviews as posted on any active Platform."
        - "Deleting a Platform with existing ReviewPlatformStatus records prompts to set is_active = false (soft delete / archive) to preserve statistics."
        - "Users can reorder Platforms via sort_order."

    - id: "FEAT-07"
      name: "Beta Reading & Manuscript Correction"
      rules:
        - "When current_page == page_count and source_type == 'BETA_READ', prompt user to move workflow_status to 'BETA_FEEDBACK'."
        - "Users can log BetaReadFeedback items linked to a Book with category and location_reference (page/chapter)."
        - "Users can export all BetaReadFeedback items for a Book as Markdown, Plain Text, or CSV to send to the author."
        - "Books with is_confidential = true display a confidentiality warning badge and hide quick-share-to-social buttons."
        - "After feedback is sent (feedback_sent_at != null), user can mark Book as 'COMPLETED_INTERNAL' or move to 'REVIEW_QUEUE'."

    - id: "FEAT-08"
      name: "Instagram Integration & Follower Tracking"
      rules:
        - "Store daily InstagramMetricSnapshot to compute growth over 7d, 30d, and 365d."
        - "Allow linking a Book's Instagram ReviewPlatformStatus directly to an Instagram media item via external_media_id."
        - "Periodically refresh likes_count, comments_count, saves_count, and shares_count for linked posts."
        - "Trigger local milestone notification when followers_count crosses configured thresholds (e.g., 1000, 2500, 5000)."

    - id: "FEAT-09"
      name: "Data Backup, Export/Import & Clean Slate"
      operations: ["export_json_backup", "import_json_backup", "export_books_csv", "clear_seed_data"]
      rules:
        - "Users can export the full local database (Books, Platforms, ReviewPlatformStatuses, BetaReadFeedback, InstagramMetricSnapshots) to a portable JSON backup file and re-import it across devices (including between PWA and Android)."
        - "Users can export their book library to CSV for spreadsheets."
        - "Users can wipe sample/demo data with confirmation to start with an empty bookshelf while preserving default publication platforms (and ensure demo seed does not re-populate automatically after an intentional wipe)."
```

## 4. Aanbevolen Schermstructuur (UI/UX Navigatie)

1. **Home (Dashboard):**
   * Compacte **Instagram Widget** bovenaan: huidig aantal volgers met de groei van de afgelopen 30 dagen (bijv. `4.250 volgers (+128)`).
   * Uitgelicht *Primair Boek* met leesvoortgangs-slider (en een snelle knop *"Notitie / Correctie"* indien het een proeflees-exemplaar betreft). Indien er geen primair boek geselecteerd is, toont deze kaart een knop **"Kies uit Bibliotheek"** (snelle TBR-picker Bottom Sheet) naast **"Nieuw boek toevoegen"**.
   * Horizontale carrousel met overige boeken die op `Aan het lezen` staan (inclusief badge voor vertrouwelijke manuscripten).
   * Snelkoppeling (+ knop) met keuze: *Scan ISBN*, *Zoek in database*, *Manueel (of Manuscript)*.
2. **Bibliotheek:**
   * Tabbladen voor: `Wishlist`, `Verwacht`, `TBR (Ontvangen)`, `Proeflezen`, `Archief (Gepubliceerd / Afgerond)`.
   * Zoek- en filterbalk (op auteur, uitgeverij, formaat, platform, type).
   * Directe actieknop **"Maak primair"** / **"Start lezen"** op boeken in de bibliotheek (`TBR` / secundair `Aan het lezen`) om ze meteen als primair focusboek op het Dashboard te plaatsen.
3. **Recensie & Feedback Wachtrij:**
   * Gesplitst overzicht of filter tussen **Openbare Recensies** (`Wachtrij Recensie` met aftellende deadline-badges, vinkjes per actief platform en knop om Instagram-post te koppelen) en **Proeflees-feedback** (`Feedback / Correctie` met auteur-deadline en exportknop voor correctienotities).
4. **Statistieken:**
   * Tabblad **Leesstatistieken**: Staaf- en cirkeldiagrammen per jaar, auteur, uitgeverij, platform en proeflees-manuscripten.
   * Tabblad **Instagram**: Lijngrafiek met volgersevolutie, top-presterende boekrecensies (meeste saves/likes) en correlatie per genre.
5. **Instellingen:**
   * **Instagram Koppeling:** Inloggen via Meta, accountstatus bekijken, handmatige sync forceren en mijlpalen instellen.
   * **Publicatieplatformen Beheren:** Overzichtslijst met sleep-om-te-sorteren, knop om een nieuw platform toe te voegen, en opties om bestaande platformen te bewerken, archiveren of verwijderen.
   * **Koppeling met Microsoft To Do:** Inloggen, lijst kiezen, handmatige sync forceren.
   * **Gegevensbeheer & Back-up:** Volledige JSON-back-up exporteren & importeren, CSV-export van de boekenplank, en een beveiligde knop **"Voorbeelddata / Boekenplank wissen"** om met een volledig schone boekenplank te starten (met behoud van de standaard publicatieplatformen).