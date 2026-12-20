/**
 * BookDesk — Volledige Interactieve Web/PWA-versie (Offline-First met localStorage)
 * Ontworpen voor ARM Chromebooks & Android-browsers (1-op-1 met de Kotlin/Jetpack Compose specificatie).
 */

const STORAGE_KEY = 'bookdesk_state_v1';

const WORKFLOW_LABELS = {
  WISHLIST: 'Wishlist',
  EXPECTED: 'Verwacht',
  RECEIVED_TBR: 'Ontvangen (TBR)',
  READING: 'Aan het lezen',
  BETA_FEEDBACK: 'Feedback / Correctie',
  REVIEW_QUEUE: 'In wachtrij voor recensie',
  PUBLISHED: 'Gepubliceerd',
  COMPLETED_INTERNAL: 'Afgerond (Intern)'
};

const FEEDBACK_CATEGORIES = {
  TYPO_GRAMMAR: { label: 'Spelling & Taalfout', short: 'Taal' },
  PLOT_CONTINUITY: { label: 'Plot & Continuïteit', short: 'Plot' },
  CHARACTER: { label: 'Personages', short: 'Personage' },
  PACING_STYLE: { label: 'Tempo & Schrijfstijl', short: 'Stijl' },
  GENERAL: { label: 'Algemene Opmerking', short: 'Algemeen' }
};

const PLATFORM_CATEGORIES = {
  SOCIAL_MEDIA: 'Social Media',
  BOOK_COMMUNITY: 'Boekengemeenschap',
  BOOKSTORE: 'Boekhandel / Webshop',
  BLOG: 'Eigen Blog / Nieuwsbrief',
  OTHER: 'Overig'
};

const INITIAL_SEED = {
  darkMode: false,
  activeTab: 'dashboard', // dashboard | library | queue | stats | settings
  selectedBookId: null,
  detailSubTab: 'review', // review | beta
  queueSegment: 'reviews', // reviews | beta
  libraryFilter: 'ALL',
  libraryQuery: '',
  statsFilters: { year: '2026', genre: 'ALL', publisher: 'ALL', author: 'ALL' },

  platforms: [
    { id: 'plat-instagram', name: 'Instagram', category: 'SOCIAL_MEDIA', baseUrl: 'https://instagram.com', isActive: true, sortOrder: 1 },
    { id: 'plat-goodreads', name: 'Goodreads', category: 'BOOK_COMMUNITY', baseUrl: 'https://goodreads.com', isActive: true, sortOrder: 2 },
    { id: 'plat-hebban', name: 'Hebban', category: 'BOOK_COMMUNITY', baseUrl: 'https://hebban.nl', isActive: true, sortOrder: 3 },
    { id: 'plat-standaard', name: 'Standaard Boekhandel', category: 'BOOKSTORE', baseUrl: 'https://standaardboekhandel.be', isActive: true, sortOrder: 4 },
    { id: 'plat-blog', name: 'Eigen Boekenblog', category: 'BLOG', baseUrl: 'https://mijnboekenplank.be', isActive: true, sortOrder: 5 }
  ],

  books: [
    {
      id: 'book-primary-1',
      isbn: '9789024598748',
      title: 'De Zeven Stiltes van Antwerpen',
      authors: ['Lize Spit'],
      publisher: 'Das Mag',
      genre: 'Literaire Fictie',
      pageCount: 368,
      currentPage: 236,
      coverUrl: null,
      coverAccentHex: '#234A38',
      format: 'Hardcover',
      sourceType: 'ARC',
      isBetaRead: false,
      isConfidential: false,
      authorContact: null,
      workflowStatus: 'READING',
      isPrimaryRead: true,
      rating: 4.5,
      year: '2026',
      reviewDeadline: '2027-01-14',
      notes: 'Prachtige atmosferische opbouw in deel II. Quote op p. 184 bewaren voor carrousel-slide op Instagram!',
      msTodoTaskId: null
    },
    {
      id: 'book-beta-2',
      isbn: null,
      title: 'Koper & Nevel (Concept v2)',
      authors: ['Jeroen Olyslaegers'],
      publisher: 'De Bezige Bij',
      genre: 'Historische Roman',
      pageCount: 412,
      currentPage: 178,
      coverUrl: null,
      coverAccentHex: '#8E2A3A',
      format: 'Manuscript',
      sourceType: 'BETA_READ',
      isBetaRead: true,
      isConfidential: true,
      authorContact: 'jeroen.redactie@bezigebij.nl',
      workflowStatus: 'READING',
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      reviewDeadline: '2027-01-05',
      notes: 'Focus op historische continuïteit in hoofdstuk 4-9 en spreektaal van het hoofdpersonage.',
      msTodoTaskId: null
    },
    {
      id: 'book-sec-3',
      isbn: '9789403188423',
      title: 'Zout op mijn huid & andere essays',
      authors: ['Griet Op de Beeck'],
      publisher: 'Prometheus',
      genre: 'Non-fictie',
      pageCount: 224,
      currentPage: 94,
      coverUrl: null,
      coverAccentHex: '#8C6828',
      format: 'Luisterboek',
      sourceType: 'Eigen aankoop',
      isBetaRead: false,
      isConfidential: false,
      authorContact: null,
      workflowStatus: 'READING',
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      reviewDeadline: null,
      notes: '',
      msTodoTaskId: null
    },
    {
      id: 'book-queue-1',
      isbn: '9789021468129',
      title: 'Het Lied van de Kade',
      authors: ['Stefan Hertmans'],
      publisher: 'De Bezige Bij',
      genre: 'Historische Roman',
      pageCount: 312,
      currentPage: 312,
      coverUrl: null,
      coverAccentHex: '#C45C3E',
      format: 'Hardcover',
      sourceType: 'Recensie-exemplaar',
      isBetaRead: false,
      isConfidential: false,
      authorContact: null,
      workflowStatus: 'REVIEW_QUEUE',
      isPrimaryRead: false,
      rating: 4.5,
      year: '2026',
      reviewDeadline: '2026-12-24',
      notes: 'Rijke beeldspraak, traag middenstuk maar verpletterende finale. 4.5 sterren!',
      msTodoTaskId: null
    },
    {
      id: 'book-queue-2',
      isbn: '9789044548921',
      title: 'Nachtbloesem',
      authors: ['Hanna Bervoets'],
      publisher: 'Pluim',
      genre: 'Psychologische Thriller',
      pageCount: 276,
      currentPage: 276,
      coverUrl: null,
      coverAccentHex: '#344E68',
      format: 'Paperback',
      sourceType: 'ARC',
      isBetaRead: false,
      isConfidential: false,
      authorContact: null,
      workflowStatus: 'REVIEW_QUEUE',
      isPrimaryRead: false,
      rating: 4.0,
      year: '2026',
      reviewDeadline: '2026-12-29',
      notes: 'Scherpe maatschappijkritiek, leest als een trein. Perfect voor een Bookstagram Reel.',
      msTodoTaskId: null
    },
    {
      id: 'book-queue-beta',
      isbn: null,
      title: 'Schaduw over de Schelde (Draft)',
      authors: ['Annelies Verbeke'],
      publisher: 'De Geus',
      genre: 'Literaire Thriller',
      pageCount: 295,
      currentPage: 295,
      coverUrl: null,
      coverAccentHex: '#6E354B',
      format: 'Manuscript',
      sourceType: 'BETA_READ',
      isBetaRead: true,
      isConfidential: true,
      authorContact: 'annelies@auteurspost.be',
      workflowStatus: 'BETA_FEEDBACK',
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      reviewDeadline: '2026-12-23',
      notes: 'Alle opmerkingen verzameld — klaar om als Markdown te exporteren voor Annelies.',
      msTodoTaskId: null
    },
    {
      id: 'book-tbr-1',
      isbn: '9789023487654',
      title: 'De Botanische Bibliotheek',
      authors: ['Charlotte Van den Broeck'],
      publisher: 'De Arbeiderspers',
      genre: 'Non-fictie',
      pageCount: 256,
      currentPage: 0,
      coverUrl: null,
      coverAccentHex: '#2E6B47',
      format: 'Paperback',
      sourceType: 'Recensie-exemplaar',
      isBetaRead: false,
      isConfidential: false,
      workflowStatus: 'RECEIVED_TBR',
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      reviewDeadline: null,
      notes: '',
      msTodoTaskId: null
    },
    {
      id: 'book-expected-1',
      isbn: '9789029551106',
      title: 'Winterlicht in Oostende',
      authors: ['Tom Lanoye'],
      publisher: 'Prometheus',
      genre: 'Literaire Fictie',
      pageCount: 340,
      currentPage: 0,
      coverUrl: null,
      coverAccentHex: '#2A5B6C',
      format: 'Hardcover',
      sourceType: 'ARC',
      isBetaRead: false,
      isConfidential: false,
      workflowStatus: 'EXPECTED',
      isPrimaryRead: false,
      rating: null,
      year: '2027',
      reviewDeadline: null,
      notes: '',
      msTodoTaskId: null
    },
    {
      id: 'book-pub-1',
      isbn: '9789021435619',
      title: 'Al het blauw van de hemel',
      authors: ['Mélissa Da Costa'],
      publisher: 'Manteau',
      genre: 'Literaire Fictie',
      pageCount: 656,
      currentPage: 656,
      coverUrl: null,
      coverAccentHex: '#3A6B88',
      format: 'Paperback',
      sourceType: 'Recensie-exemplaar',
      isBetaRead: false,
      isConfidential: false,
      workflowStatus: 'PUBLISHED',
      isPrimaryRead: false,
      rating: 5.0,
      year: '2026',
      reviewDeadline: null,
      notes: 'Hoogste aantal saves op Instagram dit najaar!',
      msTodoTaskId: null
    },
    {
      id: 'book-wish-1',
      isbn: '9789026364129',
      title: 'De Kaart van Vergeten Steden',
      authors: ['Ilja Leonard Pfeijffer'],
      publisher: 'De Arbeiderspers',
      genre: 'Historische Roman',
      pageCount: 480,
      currentPage: 0,
      coverUrl: null,
      coverAccentHex: '#7A542E',
      format: 'Hardcover',
      sourceType: 'Eigen aankoop',
      isBetaRead: false,
      isConfidential: false,
      workflowStatus: 'WISHLIST',
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      reviewDeadline: null,
      notes: '',
      msTodoTaskId: 'MS-TODO-001'
    },
    {
      id: 'book-wish-2',
      isbn: '9789463812092',
      title: 'Brief aan de Nachtwaker',
      authors: ['Connie Palmen'],
      publisher: 'Prometheus',
      genre: 'Literaire Fictie',
      pageCount: 240,
      currentPage: 0,
      coverUrl: null,
      coverAccentHex: '#4C3B63',
      format: 'Hardcover',
      sourceType: 'Recensie-exemplaar',
      isBetaRead: false,
      isConfidential: false,
      workflowStatus: 'WISHLIST',
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      reviewDeadline: null,
      notes: '',
      msTodoTaskId: 'MS-TODO-002'
    }
  ],

  reviewStatuses: [
    { bookId: 'book-queue-1', platformId: 'plat-goodreads', isPosted: true },
    { bookId: 'book-queue-1', platformId: 'plat-hebban', isPosted: true },
    { bookId: 'book-pub-1', platformId: 'plat-instagram', isPosted: true, externalMediaId: '1798432194821', caption: '5 sterren voor Al het blauw van de hemel — bewaar deze tip!', likes: 642, comments: 78, saves: 214 },
    { bookId: 'book-pub-1', platformId: 'plat-goodreads', isPosted: true },
    { bookId: 'book-pub-1', platformId: 'plat-hebban', isPosted: true }
  ],

  betaFeedback: [
    { id: 'fb-1', bookId: 'book-beta-2', category: 'PLOT_CONTINUITY', location: 'Hfdst. 3, p. 48', comment: 'Hier draagt Clara haar zilveren medaillon, terwijl ze het in hoofdstuk 1 op de kade verloren was.', isResolved: false },
    { id: 'fb-2', bookId: 'book-beta-2', category: 'PACING_STYLE', location: 'Hfdst. 6, p. 112-119', comment: 'De dialoog in de drukkerij voelt iets te uitleggerig; inkorten met ~1,5 pagina houdt de spanning strakker.', isResolved: false },
    { id: 'fb-3', bookId: 'book-beta-2', category: 'TYPO_GRAMMAR', location: 'Hfdst. 7, p. 143', comment: "Tikfout in alinea 2: 'onmiddelijk' -> 'onmiddellijk'.", isResolved: true },
    { id: 'fb-4', bookId: 'book-queue-beta', category: 'CHARACTER', location: 'Hfdst. 14, p. 210', comment: 'De ommezwaai van inspecteur De Vries komt erg plotseling; één extra scène vooraf helpt zijn motivatie.', isResolved: false }
  ],

  instagramSnapshots: [
    { label: 'Jul', followers: 3680, engagement: 5.1 },
    { label: 'Aug', followers: 3815, engagement: 5.4 },
    { label: 'Sep', followers: 3940, engagement: 5.6 },
    { label: 'Okt', followers: 4110, engagement: 6.2 },
    { label: 'Nov', followers: 4295, engagement: 6.5 },
    { label: 'Dec', followers: 4482, engagement: 6.8 }
  ],

  recentInstagramPosts: [
    { mediaId: '1801294821901', caption: 'Recensie: Het Lied van de Kade — Stefan Hertmans op zijn best (4,5★)', likes: 418, comments: 52, saves: 149 },
    { mediaId: '1801184710023', caption: 'Reel: 3 psychologische thrillers voor donkere winteravonden', likes: 539, comments: 64, saves: 196 },
    { mediaId: '1798432194821', caption: '5 sterren voor Al het blauw van de hemel — bewaar deze tip!', likes: 642, comments: 78, saves: 214 }
  ]
};

function loadState() {
  try {
    const raw = localStorage.getItem(STORAGE_KEY);
    if (raw) {
      return { ...INITIAL_SEED, ...JSON.parse(raw) };
    }
  } catch (_) {}
  return structuredClone(INITIAL_SEED);
}

let state = loadState();

function saveState() {
  try {
    localStorage.setItem(STORAGE_KEY, JSON.stringify(state));
  } catch (_) {}
}

function setState(updater) {
  updater(state);
  saveState();
  renderApp();
}

function escapeHtml(str) {
  return String(str ?? '')
    .replace(/&/g, '&amp;')
    .replace(/</g, '&lt;')
    .replace(/>/g, '&gt;')
    .replace(/"/g, '&quot;');
}

function formatNlNumber(n) {
  return Number(n || 0).toLocaleString('nl-BE');
}

function showToast(msg) {
  const root = document.getElementById('toast-root');
  root.innerHTML = `<div class="toast">${escapeHtml(msg)}</div>`;
  clearTimeout(window.__toastTimer);
  window.__toastTimer = setTimeout(() => {
    root.innerHTML = '';
  }, 2600);
}

function renderBookCover(book, width = 104, height = 154) {
  const bg = book.coverAccentHex || '#234A38';
  const titleSize = width >= 105 ? '0.86rem' : '0.68rem';
  const ndaBadge = book.isConfidential ? `<span class="nda-corner">🔒 NDA</span>` : '';

  if (book.coverUrl) {
    return `
      <div class="book-cover" style="width:${width}px;height:${height}px;background:${bg}">
        <img src="${escapeHtml(book.coverUrl)}" alt="${escapeHtml(book.title)}" />
        ${ndaBadge}
      </div>
    `;
  }

  const topLabel = book.isBetaRead ? '📄 MANUSCRIPT' : (book.publisher || 'BOOKDESK');
  return `
    <div class="book-cover" style="width:${width}px;height:${height}px;background:linear-gradient(145deg, ${bg}, #141A17)">
      <div class="book-spine"></div>
      <div class="book-cover-inner">
        <div class="book-cover-pub">${escapeHtml(topLabel)}</div>
        <div class="book-cover-title" style="font-size:${titleSize}">${escapeHtml(book.title)}</div>
        <div class="book-cover-author">${escapeHtml((book.authors || []).join(', '))}</div>
      </div>
      ${ndaBadge}
    </div>
  `;
}

function getDeadlinePill(dateStr) {
  if (!dateStr) return '';
  const today = new Date('2026-12-20T00:00:00');
  const target = new Date(dateStr + 'T00:00:00');
  const diffDays = Math.round((target - today) / (1000 * 60 * 60 * 24));
  const urgent = diffDays <= 5;
  const label = diffDays < 0
    ? `Verlopen (${-diffDays}d)`
    : diffDays === 0
      ? 'Deadline vandaag'
      : `Nog ${diffDays} dagen`;
  return `<span class="pill ${urgent ? 'pill-secondary' : 'pill-neutral'}">⏱ ${label}</span>`;
}

function getPrimaryBook() {
  return state.books.find((b) => b.workflowStatus === 'READING' && b.isPrimaryRead) || null;
}

function getQueueCounts() {
  const reviews = state.books.filter((b) => b.workflowStatus === 'REVIEW_QUEUE').length;
  const beta = state.books.filter((b) => b.workflowStatus === 'BETA_FEEDBACK').length;
  return { reviews, beta, total: reviews + beta };
}

/* ---------------- SCREENS ---------------- */

function renderDashboard() {
  const primary = getPrimaryBook();
  const secondaries = state.books.filter((b) => b.workflowStatus === 'READING' && (!primary || b.id !== primary.id));
  const q = getQueueCounts();
  const snaps = state.instagramSnapshots;
  const latestIg = snaps[snaps.length - 1] || { followers: 4482 };
  const prevIg = snaps[snaps.length - 2] || { followers: 4295 };
  const growth = latestIg.followers - prevIg.followers;

  const heroHtml = primary ? (() => {
    const pct = primary.pageCount > 0 ? Math.round((primary.currentPage / primary.pageCount) * 100) : 0;
    return `
      <div class="card">
        <div class="row-between" style="margin-bottom:8px">
          <span class="pill pill-primary">✨ Nu aan het lezen • Primair focusboek</span>
          <div style="display:flex;align-items:center;gap:10px">
            <button class="icon-btn" style="padding:4px 10px;font-size:0.76rem" onclick="openPrimaryBookPickerSheet()" title="Kies een ander primair focusboek uit je Bibliotheek">⇄ Wissel boek</button>
            <strong id="hero-pct-label" style="font-size:1.25rem;color:var(--primary)">${pct}%</strong>
          </div>
        </div>
        ${primary.isConfidential ? `<div style="margin-bottom:8px"><span class="pill pill-nda">🔒 Vertrouwelijk Proeflees-manuscript</span></div>` : ''}

        <div class="hero-flex" onclick="openBookDetail('${primary.id}')">
          ${renderBookCover(primary, 114, 170)}
          <div style="flex:1">
            <h2 class="serif" style="font-size:1.38rem;line-height:1.25;margin-bottom:4px">${escapeHtml(primary.title)}</h2>
            <div style="font-weight:600;color:var(--text-secondary);margin-bottom:4px">${escapeHtml(primary.authors.join(', '))}</div>
            <div class="muted" style="font-size:0.8rem;margin-bottom:10px">
              ${escapeHtml([primary.publisher, primary.genre, primary.format].filter(Boolean).join(' • '))}
            </div>
            <span class="pill pill-neutral" id="hero-page-label">Pagina ${primary.currentPage} van ${primary.pageCount}</span>
          </div>
        </div>

        <div style="margin: 12px 0 16px">
          <div class="progress-track">
            <div class="progress-fill" id="hero-progress-bar" style="width:${pct}%"></div>
          </div>
          <input
            type="range"
            class="reading-slider"
            min="0"
            max="${primary.pageCount}"
            value="${primary.currentPage}"
            oninput="previewHeroSlider('${primary.id}', this.value, ${primary.pageCount})"
            onchange="commitBookProgress('${primary.id}', this.value)"
          />
        </div>

        <div class="btn-row">
          <button class="btn btn-tonal" style="flex:1" onclick="openQuickNoteSheet('${primary.id}')">
            📝 ${primary.isBetaRead ? 'Correctienotitie' : 'Snelle Notitie'}
          </button>
          <button class="btn btn-primary" style="flex:1.15" onclick="moveBookToQueue('${primary.id}')">
            📥 ${primary.isBetaRead ? 'Naar Feedback' : 'Naar Wachtrij'}
          </button>
        </div>
      </div>
    `;
  })() : `
    <div class="card" style="text-align:center;padding:32px">
      <h3 class="serif" style="margin-bottom:8px">Geen primair focusboek geselecteerd</h3>
      <p class="muted" style="margin-bottom:18px">Selecteer een aanwezig boek uit je Bibliotheek (TBR / Aan het lezen) of voeg een nieuw boek toe.</p>
      <div class="btn-row" style="justify-content:center">
        <button class="btn btn-primary" onclick="openPrimaryBookPickerSheet()">📚 Kies uit Bibliotheek</button>
        <button class="btn btn-tonal" onclick="openAddMethodSheet()">＋ Nieuw boek toevoegen</button>
      </div>
    </div>
  `;

  const secondariesHtml = secondaries.length > 0 ? `
    <div style="margin-top:24px">
      <div class="row-between" style="margin-bottom:12px">
        <h3 class="serif" style="font-size:1.25rem">Ook aan het lezen</h3>
        <span class="muted">${secondaries.length} secundair</span>
      </div>
      <div class="horizontal-scroll">
        ${secondaries.map((b) => {
          const pct = b.pageCount > 0 ? Math.round((b.currentPage / b.pageCount) * 100) : 0;
          return `
            <div class="card secondary-card">
              <div style="display:flex;gap:12px;align-items:center;cursor:pointer" onclick="openBookDetail('${b.id}')">
                ${renderBookCover(b, 64, 96)}
                <div style="flex:1;overflow:hidden">
                  <div style="font-weight:700;font-size:0.95rem;margin-bottom:2px">${escapeHtml(b.title)}</div>
                  <div class="muted" style="font-size:0.8rem;margin-bottom:4px">${escapeHtml(b.authors.join(', '))}</div>
                  <div style="font-size:0.76rem;font-weight:700;color:var(--primary)">${pct}% • p. ${b.currentPage}/${b.pageCount}</div>
                </div>
              </div>
              <div class="progress-track" style="margin:12px 0">
                <div class="progress-fill" style="width:${pct}%;background:var(--secondary)"></div>
              </div>
              <button class="btn btn-outline btn-sm" style="width:100%" onclick="promoteToPrimary('${b.id}')">
                ⭐ Maak primair focusboek
              </button>
            </div>
          `;
        }).join('')}
      </div>
    </div>
  ` : '';

  return `
    <div class="top-bar">
      <div>
        <div class="eyebrow">Jouw Leeswerkplek</div>
        <h1 class="page-title">Welkom terug op BookDesk</h1>
      </div>
      <button class="icon-btn" onclick="toggleTheme()" title="Wissel licht/donker thema">
        ${state.darkMode ? '☀️ Licht' : '🌙 Donker'}
      </button>
    </div>

    <div class="widget-grid">
      <div class="card stat-widget" onclick="switchTab('queue')">
        <div class="row-between">
          <span class="muted" style="font-weight:600;font-size:0.8rem">Recensiewachtrij</span>
          <span>✍️</span>
        </div>
        <div class="stat-value">${q.total}</div>
        <div class="muted" style="font-size:0.78rem">${q.reviews} recensies • ${q.beta} proeflees</div>
        <div style="font-size:0.75rem;font-weight:700;color:var(--secondary);margin-top:4px">Open wachtrij →</div>
      </div>

      <div class="card stat-widget" onclick="switchTab('stats')">
        <div class="row-between">
          <span class="muted" style="font-weight:600;font-size:0.8rem">Instagram</span>
          <span>📈</span>
        </div>
        <div class="stat-value">${formatNlNumber(latestIg.followers)}</div>
        <div class="muted" style="font-size:0.78rem">Volgers (laatste 30d)</div>
        <div style="font-size:0.75rem;font-weight:700;color:var(--success);margin-top:4px">+${growth} deze maand</div>
      </div>
    </div>

    ${heroHtml}
    ${secondariesHtml}

    <button class="fab" onclick="openAddMethodSheet()">
      <span style="font-size:1.15rem">＋</span> Boek toevoegen
    </button>
  `;
}

function renderQueue() {
  const activePlatforms = state.platforms.filter((p) => p.isActive).sort((a, b) => a.sortOrder - b.sortOrder);
  const reviewBooks = state.books.filter((b) => b.workflowStatus === 'REVIEW_QUEUE');
  const betaBooks = state.books.filter((b) => b.workflowStatus === 'BETA_FEEDBACK');

  const listHtml = state.queueSegment === 'reviews'
    ? (reviewBooks.length === 0 ? `<div class="card"><p class="muted">Je recensiewachtrij is helemaal leeg!</p></div>` : reviewBooks.map((book) => {
        const statuses = state.reviewStatuses.filter((s) => s.bookId === book.id);
        const postedCount = activePlatforms.filter((p) => statuses.some((s) => s.platformId === p.id && s.isPosted)).length;
        const pct = activePlatforms.length > 0 ? Math.round((postedCount / activePlatforms.length) * 100) : 0;
        const igPlat = activePlatforms.find((p) => p.name.toLowerCase() === 'instagram');
        const igStatus = igPlat ? statuses.find((s) => s.platformId === igPlat.id && s.externalMediaId) : null;

        return `
          <div class="card">
            <div style="display:flex;gap:14px;cursor:pointer" onclick="openBookDetail('${book.id}')">
              ${renderBookCover(book, 76, 114)}
              <div style="flex:1">
                <div class="row-between" style="margin-bottom:4px">
                  <span style="font-size:0.78rem;font-weight:700;color:var(--secondary)">${escapeHtml(book.publisher || book.sourceType)}</span>
                  ${getDeadlinePill(book.reviewDeadline)}
                </div>
                <h3 class="serif" style="font-size:1.2rem;margin-bottom:2px">${escapeHtml(book.title)}</h3>
                <div class="muted" style="margin-bottom:6px">${escapeHtml(book.authors.join(', '))}</div>
                <div style="color:var(--tertiary);font-size:0.9rem;font-weight:700">
                  ${'★'.repeat(Math.round(book.rating || 0))}${'☆'.repeat(5 - Math.round(book.rating || 0))}
                  <span class="muted" style="font-weight:500">${book.rating ? book.rating.toFixed(1) : ''}</span>
                </div>
              </div>
            </div>

            <div style="margin:14px 0 10px">
              <div class="row-between" style="margin-bottom:6px">
                <span style="font-size:0.84rem;font-weight:700">Publicatie-checklist</span>
                <span style="font-size:0.8rem;font-weight:700;color:var(--primary)">${postedCount} van ${activePlatforms.length} platformen</span>
              </div>
              <div class="progress-track">
                <div class="progress-fill" style="width:${pct}%"></div>
              </div>
            </div>

            <div class="chip-wrap" style="margin-bottom:14px">
              ${activePlatforms.map((plat) => {
                const isPosted = statuses.some((s) => s.platformId === plat.id && s.isPosted);
                return `
                  <button class="platform-chip ${isPosted ? 'posted' : ''}" onclick="togglePlatformStatus('${book.id}', '${plat.id}')">
                    ${isPosted ? '✓ ' : ''}${escapeHtml(plat.name)}
                  </button>
                `;
              }).join('')}
            </div>

            ${igStatus ? `
              <div style="background:var(--primary-container);color:var(--on-primary-container);padding:10px 14px;border-radius:14px;margin-bottom:12px;display:flex;justify-content:space-between;align-items:center;gap:10px">
                <div style="overflow:hidden">
                  <div style="font-size:0.7rem;font-weight:800;color:var(--ig-magenta)">GEKOPPELDE INSTAGRAM-POST</div>
                  <div style="font-size:0.82rem;white-space:nowrap;overflow:hidden;text-overflow:ellipsis">${escapeHtml(igStatus.caption)}</div>
                </div>
                <div style="font-size:0.8rem;font-weight:700;flex-shrink:0">♥ ${igStatus.likes} &nbsp; 🔖 ${igStatus.saves}</div>
              </div>
            ` : ''}

            <div class="btn-row">
              <button class="btn btn-outline btn-sm" style="flex:1" onclick="openInstagramLinkerSheet('${book.id}')">
                🔗 ${igStatus ? 'Wijzig IG-post' : 'Koppel IG-post'}
              </button>
              <button class="btn btn-primary btn-sm" style="flex:1" onclick="changeBookStatus('${book.id}', 'PUBLISHED')">
                ✅ Markeer Gepubliceerd
              </button>
            </div>
          </div>
        `;
      }).join(''))
    : (betaBooks.length === 0 ? `<div class="card"><p class="muted">Geen uitgelezen manuscripten wachtend op verzending naar auteur.</p></div>` : betaBooks.map((book) => `
        <div class="card">
          ${book.isConfidential ? `<div style="margin-bottom:8px"><span class="pill pill-nda">🔒 Vertrouwelijk Proeflees-manuscript</span></div>` : ''}
          <div style="display:flex;gap:14px;align-items:center;margin-bottom:14px">
            ${renderBookCover(book, 70, 104)}
            <div style="flex:1">
              <h3 class="serif" style="font-size:1.18rem">${escapeHtml(book.title)}</h3>
              <div class="muted">${escapeHtml(book.authors.join(', '))} • ${escapeHtml(book.authorContact || 'Auteur')}</div>
              <div style="margin-top:6px">${getDeadlinePill(book.reviewDeadline)}</div>
            </div>
          </div>
          <div class="btn-row">
            <button class="btn btn-outline btn-sm" style="flex:1" onclick="openBookDetail('${book.id}', 'beta')">📤 Notities & Export (MD)</button>
            <button class="btn btn-primary btn-sm" style="flex:1" onclick="changeBookStatus('${book.id}', 'COMPLETED_INTERNAL')">✓ Verstuurd naar auteur</button>
          </div>
        </div>
      `).join(''));

  return `
    <div class="top-bar">
      <div>
        <div class="eyebrow">Workflow & Publicatie</div>
        <h1 class="page-title">Recensie- & Feedbackwachtrij</h1>
      </div>
    </div>

    <div style="background:var(--surface-variant);padding:10px 14px;border-radius:14px;margin-bottom:16px;display:flex;justify-content:space-between;font-size:0.76rem;color:var(--text-secondary)">
      <span>Verwacht</span><span>→</span><span>Ontvangen</span><span>→</span><span>Lezen</span><span>→</span>
      <strong style="color:var(--primary)">Wachtrij</strong><span>→</span><span>Gepubliceerd</span>
    </div>

    <div class="tabs-bar">
      <button class="filter-chip ${state.queueSegment === 'reviews' ? 'active' : ''}" onclick="setQueueSegment('reviews')">
        Openbare Recensies (${reviewBooks.length})
      </button>
      <button class="filter-chip ${state.queueSegment === 'beta' ? 'active' : ''}" onclick="setQueueSegment('beta')">
        Proeflees-feedback (${betaBooks.length})
      </button>
    </div>

    <div class="stack">${listHtml}</div>
  `;
}

function renderBookDetail(book) {
  const activePlatforms = state.platforms.filter((p) => p.isActive).sort((a, b) => a.sortOrder - b.sortOrder);
  const statuses = state.reviewStatuses.filter((s) => s.bookId === book.id);
  const feedbackItems = state.betaFeedback.filter((f) => f.bookId === book.id);
  const pct = book.pageCount > 0 ? Math.round((book.currentPage / book.pageCount) * 100) : 0;
  const igPlat = activePlatforms.find((p) => p.name.toLowerCase() === 'instagram');
  const igStatus = igPlat ? statuses.find((s) => s.platformId === igPlat.id && s.externalMediaId) : null;

  const subTabContent = state.detailSubTab === 'review' ? `
    <div class="card">
      <div class="row-between" style="margin-bottom:8px">
        <strong>Leesvoortgang</strong>
        <span style="font-weight:700;color:var(--primary)" id="detail-page-label">Pagina ${book.currentPage} / ${book.pageCount} (${pct}%)</span>
      </div>
      <input
        type="range"
        class="reading-slider"
        min="0"
        max="${book.pageCount}"
        value="${book.currentPage}"
        onchange="commitBookProgress('${book.id}', this.value)"
      />
    </div>

    <div class="card">
      <h3 class="serif" style="font-size:1.15rem;margin-bottom:8px">Publicatieplatformen</h3>
      ${book.isConfidential ? `<p style="font-size:0.82rem;color:var(--secondary);margin-bottom:10px">⚠️ Dit boek staat onder Embargo/NDA. Deel nog geen openbare recensie op sociale media vóór vrijgave.</p>` : ''}
      <div class="chip-wrap">
        ${activePlatforms.map((plat) => {
          const isPosted = statuses.some((s) => s.platformId === plat.id && s.isPosted);
          return `
            <button class="platform-chip ${isPosted ? 'posted' : ''}" onclick="togglePlatformStatus('${book.id}', '${plat.id}')">
              ${isPosted ? '✓ ' : ''}${escapeHtml(plat.name)}
            </button>
          `;
        }).join('')}
      </div>

      ${!book.isConfidential ? `
        <hr style="border:none;border-top:1px solid var(--outline);margin:16px 0" />
        <div class="row-between">
          <div>
            <div style="font-size:0.84rem;font-weight:700;color:var(--ig-magenta)">Instagram Engagement Tracking</div>
            <div class="muted" style="font-size:0.8rem">
              ${igStatus ? `Gekoppeld: ♥ ${igStatus.likes} likes • 🔖 ${igStatus.saves} saves • 💬 ${igStatus.comments}` : 'Koppel je recensie-post om likes & saves te volgen.'}
            </div>
          </div>
          <button class="btn btn-tonal btn-sm" onclick="openInstagramLinkerSheet('${book.id}')">
            🔗 ${igStatus ? 'Wijzig' : 'Koppel'}
          </button>
        </div>
      ` : ''}
    </div>

    <div class="card">
      <h3 class="serif" style="font-size:1.15rem;margin-bottom:10px">Recensie-invalshoek & Quotes</h3>
      <textarea id="detail-notes-input" rows="4" placeholder="Noteer hier je favoriete citaten en kernpunten...">${escapeHtml(book.notes || '')}</textarea>
      <div style="display:flex;justify-content:flex-end;margin-top:10px">
        <button class="btn btn-primary btn-sm" onclick="saveDetailNotes('${book.id}')">Notities bewaren</button>
      </div>
    </div>
  ` : `
    <div class="card">
      <h3 class="serif" style="font-size:1.15rem;margin-bottom:4px">Proeflees- & Correctiewerkplek (Beta Read)</h3>
      <p class="muted" style="margin-bottom:14px">Leg gestructureerde feedback per hoofdstuk of pagina vast en exporteer als Markdown-rapport voor de auteur.</p>
      <div class="btn-row">
        <button class="btn btn-primary btn-sm" style="flex:1" onclick="openAddFeedbackSheet('${book.id}')">＋ Nieuwe opmerking</button>
        <button class="btn btn-outline btn-sm" style="flex:1" onclick="openMarkdownExportSheet('${book.id}')">📤 Exporteer Markdown (${feedbackItems.length})</button>
      </div>
    </div>

    ${feedbackItems.length === 0 ? `
      <div class="card"><p class="muted">Nog geen correctienotities toegevoegd voor dit manuscript.</p></div>
    ` : feedbackItems.map((fb) => {
      const cat = FEEDBACK_CATEGORIES[fb.category] || FEEDBACK_CATEGORIES.GENERAL;
      return `
        <div class="card" style="padding:14px 18px;cursor:pointer" onclick="toggleFeedbackResolved('${fb.id}')">
          <div style="display:flex;gap:12px;align-items:flex-start">
            <span style="font-size:1.15rem">${fb.isResolved ? '✅' : '⭕'}</span>
            <div style="flex:1">
              <div style="display:flex;gap:8px;align-items:center;margin-bottom:4px">
                <span class="pill pill-secondary" style="padding:2px 8px;font-size:0.7rem">${cat.short}</span>
                <strong style="font-size:0.84rem;color:var(--primary)">${escapeHtml(fb.location)}</strong>
              </div>
              <div style="${fb.isResolved ? 'text-decoration:line-through;opacity:0.65' : ''}">${escapeHtml(fb.comment)}</div>
            </div>
          </div>
        </div>
      `;
    }).join('')}
  `;

  return `
    <div class="top-bar">
      <button class="icon-btn" onclick="closeBookDetail()">← Terug</button>
      <button class="icon-btn" onclick="openStatusChangeSheet('${book.id}')">⇄ Status: ${WORKFLOW_LABELS[book.workflowStatus]}</button>
    </div>

    <div class="stack">
      <div class="card">
        ${book.isConfidential ? `<div style="margin-bottom:10px"><span class="pill pill-nda">🔒 Vertrouwelijk Proeflees-manuscript (Onder Embargo)</span></div>` : ''}
        <div style="display:flex;gap:18px;align-items:flex-start">
          ${renderBookCover(book, 110, 164)}
          <div style="flex:1">
            <span class="pill pill-primary" style="margin-bottom:8px">${WORKFLOW_LABELS[book.workflowStatus]}</span>
            <h1 class="serif" style="font-size:1.45rem;line-height:1.25;margin-bottom:4px">${escapeHtml(book.title)}</h1>
            <div style="font-weight:600;color:var(--text-secondary);margin-bottom:4px">${escapeHtml(book.authors.join(', '))}</div>
            <div class="muted" style="font-size:0.8rem">
              ${escapeHtml([book.publisher, book.genre, book.format].filter(Boolean).join(' • '))}
            </div>
            ${book.isbn ? `<div class="muted" style="font-size:0.76rem;margin-top:4px">ISBN ${escapeHtml(book.isbn)}</div>` : ''}
            ${book.authorContact ? `<div style="font-size:0.78rem;color:var(--primary);font-weight:600;margin-top:4px">Auteur: ${escapeHtml(book.authorContact)}</div>` : ''}
          </div>
        </div>

        <hr style="border:none;border-top:1px solid var(--outline);margin:16px 0" />

        <div class="row-between" style="flex-wrap:wrap;gap:12px">
          <div>
            <div class="muted" style="font-size:0.76rem">Beoordeling</div>
            <div style="font-size:1.35rem;cursor:pointer;color:var(--tertiary)">
              ${[1, 2, 3, 4, 5].map((star) => `
                <span onclick="setBookRating('${book.id}', ${star})">${(book.rating || 0) >= star ? '★' : '☆'}</span>
              `).join('')}
            </div>
          </div>

          <div style="display:flex;align-items:center;gap:12px;flex-wrap:wrap">
            ${book.workflowStatus === 'READING' && book.isPrimaryRead
              ? `<button class="btn btn-tonal btn-sm" onclick="unsetPrimaryBook('${book.id}')">✨ Actief primair (zet op secundair)</button>`
              : `<button class="btn btn-primary btn-sm" onclick="promoteToPrimary('${book.id}')">⭐ Maak primair focusboek</button>`
            }
            <label style="display:flex;align-items:center;gap:8px;font-size:0.84rem;font-weight:600;cursor:pointer">
              <input type="checkbox" ${book.isConfidential ? 'checked' : ''} onchange="toggleBookConfidential('${book.id}', this.checked)" />
              Embargo / NDA
            </label>
          </div>
        </div>
      </div>

      <div class="tabs-bar" style="margin-bottom:0">
        <button class="filter-chip ${state.detailSubTab === 'review' ? 'active' : ''}" style="flex:1" onclick="setDetailSubTab('review')">
          Recensie & Platformen
        </button>
        <button class="filter-chip ${state.detailSubTab === 'beta' ? 'active' : ''}" style="flex:1" onclick="setDetailSubTab('beta')">
          Proeflezen (${feedbackItems.length})
        </button>
      </div>

      ${subTabContent}
    </div>
  `;
}

function renderLibrary() {
  const filters = [
    { id: 'ALL', label: 'Alle' },
    { id: 'TBR', label: 'Ontvangen (TBR)' },
    { id: 'EXPECTED', label: 'Verwacht' },
    { id: 'BETA', label: 'Proeflezen' },
    { id: 'WISHLIST', label: 'Wishlist (MS To Do)' },
    { id: 'ARCHIVE', label: 'Archief' }
  ];

  const q = state.libraryQuery.trim().toLowerCase();
  const books = state.books.filter((b) => {
    const matchTab =
      state.libraryFilter === 'ALL' ? true :
      state.libraryFilter === 'TBR' ? (b.workflowStatus === 'RECEIVED_TBR' || b.workflowStatus === 'READING') :
      state.libraryFilter === 'EXPECTED' ? b.workflowStatus === 'EXPECTED' :
      state.libraryFilter === 'BETA' ? b.isBetaRead :
      state.libraryFilter === 'WISHLIST' ? b.workflowStatus === 'WISHLIST' :
      (b.workflowStatus === 'PUBLISHED' || b.workflowStatus === 'COMPLETED_INTERNAL');

    const matchQuery = !q ||
      b.title.toLowerCase().includes(q) ||
      b.authors.join(', ').toLowerCase().includes(q) ||
      (b.publisher || '').toLowerCase().includes(q);
    return matchTab && matchQuery;
  });

  return `
    <div class="top-bar">
      <div>
        <div class="eyebrow">Digitale Boekenplank</div>
        <h1 class="page-title">Bibliotheek & Wishlist</h1>
      </div>
      <div style="display:flex;gap:8px">
        <button class="icon-btn" onclick="openIsbnScannerSheet()">📷 ISBN</button>
        <button class="icon-btn" onclick="openOnlineSearchSheet()">🔍 Online DB</button>
      </div>
    </div>

    <div class="field">
      <input
        class="input"
        type="search"
        placeholder="Filter je plank op titel, auteur of uitgeverij..."
        value="${escapeHtml(state.libraryQuery)}"
        oninput="updateLibraryQuery(this.value)"
      />
    </div>

    <div class="tabs-bar">
      ${filters.map((f) => `
        <button class="filter-chip ${state.libraryFilter === f.id ? 'active' : ''}" onclick="setLibraryFilter('${f.id}')">
          ${f.label}
        </button>
      `).join('')}
    </div>

    ${state.libraryFilter === 'WISHLIST' ? `
      <div class="card" style="background:var(--primary-container);color:var(--on-primary-container);margin-bottom:16px">
        <div class="row-between">
          <div>
            <strong>2-wegs Microsoft To Do Sync actief</strong>
            <div style="font-size:0.8rem;opacity:0.85">Verplaatsen naar 'Ontvangen' vinkt de taak automatisch af in Microsoft To Do.</div>
          </div>
          <button class="btn btn-primary btn-sm" onclick="syncMicrosoftTodo()">🔄 Sync nu</button>
        </div>
      </div>
    ` : ''}

    <div class="stack">
      ${books.map((b) => {
        const isPrimary = b.workflowStatus === 'READING' && b.isPrimaryRead;
        const canStartPrimary = !isPrimary && ['RECEIVED_TBR', 'READING', 'EXPECTED'].includes(b.workflowStatus);
        return `
        <div class="card" style="padding:14px 16px;display:flex;gap:14px;align-items:center;cursor:pointer" onclick="openBookDetail('${b.id}')">
          ${renderBookCover(b, 62, 94)}
          <div style="flex:1">
            <div style="display:flex;gap:6px;flex-wrap:wrap;margin-bottom:4px">
              <span class="pill ${isPrimary ? 'pill-primary' : 'pill-neutral'}">${isPrimary ? '✨ Primair focusboek' : WORKFLOW_LABELS[b.workflowStatus]}</span>
            </div>
            <h3 class="serif" style="font-size:1.08rem">${escapeHtml(b.title)}</h3>
            <div class="muted" style="font-size:0.82rem">${escapeHtml([b.authors.join(', '), b.publisher].filter(Boolean).join(' • '))}</div>
            ${b.msTodoTaskId && b.workflowStatus === 'WISHLIST' ? `<div style="font-size:0.74rem;color:var(--primary);font-weight:600;margin-top:3px">✓ Gekoppeld aan Microsoft To Do (${b.msTodoTaskId})</div>` : ''}
          </div>
          <div style="display:flex;flex-direction:column;gap:6px;align-items:flex-end">
            ${b.workflowStatus === 'WISHLIST' ? `
              <button class="btn btn-outline btn-sm" onclick="event.stopPropagation(); changeBookStatus('${b.id}', 'RECEIVED_TBR')">✓ Ontvangen</button>
            ` : ''}
            ${canStartPrimary ? `
              <button class="btn btn-tonal btn-sm" onclick="event.stopPropagation(); promoteToPrimary('${b.id}')" title="Zet op Dashboard als primair focusboek">⭐ Start primair</button>
            ` : ''}
          </div>
        </div>
      `;
      }).join('')}
    </div>

    <button class="fab" onclick="openManualAddSheet()">＋ Handmatig / Manuscript</button>
  `;
}

function renderStats() {
  const f = state.statsFilters;
  const genres = ['ALL', ...new Set(state.books.map((b) => b.genre).filter(Boolean))];
  const publishers = ['ALL', ...new Set(state.books.map((b) => b.publisher).filter(Boolean))];

  const filtered = state.books.filter((b) => {
    const yOk = f.year === 'ALL' || (b.year || '2026') === f.year;
    const gOk = f.genre === 'ALL' || b.genre === f.genre;
    const pOk = f.publisher === 'ALL' || b.publisher === f.publisher;
    return yOk && gOk && pOk;
  });

  const received = filtered.filter((b) => b.workflowStatus !== 'WISHLIST' && b.workflowStatus !== 'EXPECTED').length;
  const read = filtered.filter((b) => ['REVIEW_QUEUE', 'BETA_FEEDBACK', 'PUBLISHED', 'COMPLETED_INTERNAL'].includes(b.workflowStatus)).length;
  const reviewed = filtered.filter((b) => b.workflowStatus === 'PUBLISHED').length;
  const betaCount = filtered.filter((b) => b.isBetaRead).length;

  // SVG Smooth Line Chart for Instagram Followers
  const snaps = state.instagramSnapshots;
  const minF = Math.min(...snaps.map((s) => s.followers));
  const maxF = Math.max(...snaps.map((s) => s.followers));
  const range = Math.max(1, maxF - minF);
  const w = 540, h = 150;
  const pts = snaps.map((s, idx) => {
    const x = 24 + (idx / (snaps.length - 1)) * (w - 48);
    const y = h - 24 - ((s.followers - minF) / range) * (h - 48);
    return { x, y, ...s };
  });
  const polyline = pts.map((p) => `${p.x},${p.y}`).join(' ');
  const area = `${pts[0].x},${h - 18} ${polyline} ${pts[pts.length - 1].x},${h - 18}`;

  // Publisher counts
  const pubMap = {};
  filtered.forEach((b) => {
    const k = b.publisher || 'In eigen beheer';
    pubMap[k] = (pubMap[k] || 0) + 1;
  });
  const pubEntries = Object.entries(pubMap).sort((a, b) => b[1] - a[1]);
  const maxPub = Math.max(1, ...(pubEntries.map((e) => e[1])));

  // Top IG posts
  const topIg = state.reviewStatuses
    .filter((s) => s.externalMediaId)
    .map((s) => ({ status: s, book: state.books.find((b) => b.id === s.bookId) }))
    .filter((x) => x.book);

  return `
    <div class="top-bar">
      <div>
        <div class="eyebrow">Analytics & Bereik</div>
        <h1 class="page-title">Statistieken & Instagram</h1>
      </div>
      <button class="icon-btn" onclick="refreshInstagramSnapshot()">🔄 IG Snapshot</button>
    </div>

    <div class="card" style="margin-bottom:16px;padding:14px 18px">
      <div style="display:grid;grid-template-columns:repeat(3,1fr);gap:10px">
        <div>
          <label style="font-size:0.74rem;font-weight:600;color:var(--text-secondary)">Jaar</label>
          <select onchange="setStatsFilter('year', this.value)">
            ${['2026', '2027', 'ALL'].map((y) => `<option value="${y}" ${f.year === y ? 'selected' : ''}>${y === 'ALL' ? 'Alle jaren' : y}</option>`).join('')}
          </select>
        </div>
        <div>
          <label style="font-size:0.74rem;font-weight:600;color:var(--text-secondary)">Genre</label>
          <select onchange="setStatsFilter('genre', this.value)">
            ${genres.map((g) => `<option value="${escapeHtml(g)}" ${f.genre === g ? 'selected' : ''}>${g === 'ALL' ? 'Alle genres' : escapeHtml(g)}</option>`).join('')}
          </select>
        </div>
        <div>
          <label style="font-size:0.74rem;font-weight:600;color:var(--text-secondary)">Uitgeverij</label>
          <select onchange="setStatsFilter('publisher', this.value)">
            ${publishers.map((p) => `<option value="${escapeHtml(p)}" ${f.publisher === p ? 'selected' : ''}>${p === 'ALL' ? 'Alle uitgevers' : escapeHtml(p)}</option>`).join('')}
          </select>
        </div>
      </div>
    </div>

    <div class="widget-grid">
      <div class="card"><div class="muted">Ontvangen</div><div class="stat-value" style="color:var(--primary)">${received}</div><div class="muted" style="font-size:0.76rem">Boeken op plank</div></div>
      <div class="card"><div class="muted">Gelezen</div><div class="stat-value" style="color:var(--primary)">${read}</div><div class="muted" style="font-size:0.76rem">Uitgelezen</div></div>
      <div class="card"><div class="muted">Gerecenseerd</div><div class="stat-value" style="color:var(--primary)">${reviewed}</div><div class="muted" style="font-size:0.76rem">Gepubliceerd</div></div>
      <div class="card"><div class="muted">Geproeflezen</div><div class="stat-value" style="color:var(--primary)">${betaCount}</div><div class="muted" style="font-size:0.76rem">Manuscripten</div></div>
    </div>

    <div class="stack">
      <div class="card">
        <div class="row-between" style="margin-bottom:8px">
          <div>
            <h3 class="serif" style="font-size:1.2rem">Instagram Volgersevolutie</h3>
            <div style="font-size:0.82rem;font-weight:700;color:var(--ig-magenta)">
              ${formatNlNumber(snaps[snaps.length - 1].followers)} volgers (+${snaps[snaps.length - 1].followers - snaps[0].followers} in 6 mnd • ${snaps[snaps.length - 1].engagement}% engagement)
            </div>
          </div>
        </div>
        <svg viewBox="0 0 ${w} ${h + 16}" style="width:100%;height:auto;overflow:visible">
          <defs>
            <linearGradient id="igGrad" x1="0" y1="0" x2="0" y2="1">
              <stop offset="0%" stop-color="#D62976" stop-opacity="0.30"/>
              <stop offset="100%" stop-color="#D62976" stop-opacity="0.0"/>
            </linearGradient>
          </defs>
          <polygon points="${area}" fill="url(#igGrad)" />
          <polyline points="${polyline}" fill="none" stroke="#D62976" stroke-width="3.5" stroke-linecap="round" stroke-linejoin="round" />
          ${pts.map((p) => `
            <circle cx="${p.x}" cy="${p.y}" r="5" fill="#D62976" />
            <text x="${p.x}" y="${p.y - 10}" text-anchor="middle" font-size="11" fill="currentColor" font-weight="600">${p.followers}</text>
            <text x="${p.x}" y="${h + 6}" text-anchor="middle" font-size="11" fill="gray">${p.label}</text>
          `).join('')}
        </svg>
      </div>

      <div class="card">
        <h3 class="serif" style="font-size:1.2rem;margin-bottom:12px">Samenwerkingen per Uitgeverij</h3>
        <div class="stack" style="gap:10px">
          ${pubEntries.map(([pub, count]) => `
            <div>
              <div class="row-between" style="font-size:0.86rem;margin-bottom:4px">
                <span>${escapeHtml(pub)}</span>
                <strong style="color:var(--primary)">${count} boeken</strong>
              </div>
              <div class="progress-track">
                <div class="progress-fill" style="width:${Math.round((count / maxPub) * 100)}%"></div>
              </div>
            </div>
          `).join('')}
        </div>
      </div>

      <div class="card">
        <h3 class="serif" style="font-size:1.2rem;margin-bottom:12px">Best Presterende Boekrecensies op Instagram</h3>
        ${topIg.map(({ book, status }) => `
          <div style="background:var(--surface-variant);padding:12px 14px;border-radius:14px;margin-bottom:8px" class="row-between">
            <div>
              <strong>${escapeHtml(book.title)}</strong>
              <div class="muted" style="font-size:0.8rem">${escapeHtml(book.authors.join(', '))}</div>
            </div>
            <div style="text-align:right">
              <div style="font-weight:800;color:var(--primary)">🔖 ${status.saves} saves</div>
              <div style="font-size:0.78rem;color:var(--ig-magenta)">♥ ${status.likes} • 💬 ${status.comments}</div>
            </div>
          </div>
        `).join('')}
      </div>
    </div>
  `;
}

function renderSettings() {
  return `
    <div class="top-bar">
      <div>
        <div class="eyebrow">Beheer & Koppelingen</div>
        <h1 class="page-title">Instellingen & Platformbeheer</h1>
      </div>
    </div>

    <div class="stack">
      <div class="card">
        <div class="row-between" style="margin-bottom:12px">
          <div>
            <h3 class="serif" style="font-size:1.2rem">Publicatieplatformen (CRUD)</h3>
            <div class="muted" style="font-size:0.82rem">Gebruikte platformen worden veilig gearchiveerd zodat historische statistieken behouden blijven.</div>
          </div>
          <button class="btn btn-primary btn-sm" onclick="openPlatformEditorSheet()">＋ Nieuw</button>
        </div>

        <div class="stack" style="gap:10px">
          ${state.platforms.map((p) => `
            <div style="background:${p.isActive ? 'var(--bg)' : 'var(--surface-variant)'};border:1px solid var(--outline);border-radius:14px;padding:12px 14px" class="row-between">
              <div>
                <strong>${escapeHtml(p.name)} ${p.isActive ? '' : '(Gearchiveerd)'}</strong>
                <div class="muted" style="font-size:0.78rem">${escapeHtml(PLATFORM_CATEGORIES[p.category] || p.category)} ${p.baseUrl ? '• ' + escapeHtml(p.baseUrl) : ''}</div>
              </div>
              <div style="display:flex;gap:6px">
                <button class="icon-btn" onclick="openPlatformEditorSheet('${p.id}')">✏️</button>
                ${p.isActive
                  ? `<button class="icon-btn" onclick="archiveOrDeletePlatform('${p.id}')" title="Archiveer of verwijder">🗄️</button>`
                  : `<button class="icon-btn" onclick="restorePlatform('${p.id}')" title="Herstel">♻️</button>`}
              </div>
            </div>
          `).join('')}
        </div>
      </div>

      <div class="card">
        <h3 class="serif" style="font-size:1.2rem;margin-bottom:12px">Externe API-Synchronisatie</h3>
        <div class="row-between" style="margin-bottom:14px">
          <div>
            <strong>Microsoft To Do (Microsoft Graph API)</strong>
            <div class="muted" style="font-size:0.8rem">2-wegs synchronisatie met lijst 'Boeken Wishlist'</div>
          </div>
          <button class="btn btn-outline btn-sm" onclick="syncMicrosoftTodo()">🔄 Sync To Do</button>
        </div>
        <div class="row-between">
          <div>
            <strong>Instagram Creator (Instagram Graph API)</strong>
            <div class="muted" style="font-size:0.8rem">Dagelijkse snapshot van volgers & recensie-engagement</div>
          </div>
          <button class="btn btn-outline btn-sm" onclick="refreshInstagramSnapshot()">📸 Snapshot</button>
        </div>
      </div>

      <div class="card">
        <h3 class="serif" style="font-size:1.2rem;margin-bottom:6px">Back-up, Export & Voorbeelddata</h3>
        <p class="muted" style="font-size:0.82rem;margin-bottom:16px">
          Exporteer al je boeken, recensiestatussen en proefleesnotities als back-up (JSON of CSV), zet een back-up terug, of wis de voorbeelddata om met een schone boekenplank te starten.
        </p>

        <div class="row-between" style="margin-bottom:14px">
          <div>
            <strong>Volledige Back-up Exporteren (JSON)</strong>
            <div class="muted" style="font-size:0.8rem">Bevat ${state.books.length} boeken, ${state.platforms.length} platformen & ${state.betaFeedback.length} notities</div>
          </div>
          <button class="btn btn-primary btn-sm" onclick="exportFullBackupJson()">⬇️ Export JSON</button>
        </div>

        <div class="row-between" style="margin-bottom:14px">
          <div>
            <strong>Boekenplank Exporteren (CSV)</strong>
            <div class="muted" style="font-size:0.8rem">Handig voor Excel of Google Spreadsheets</div>
          </div>
          <button class="btn btn-outline btn-sm" onclick="exportBooksCsv()">📊 Export CSV</button>
        </div>

        <div class="row-between" style="margin-bottom:14px">
          <div>
            <strong>Back-up Importeren (JSON)</strong>
            <div class="muted" style="font-size:0.8rem">Herstel een eerder geëxporteerd BookDesk JSON-bestand</div>
          </div>
          <label class="btn btn-outline btn-sm" style="cursor:pointer">
            📂 Import JSON
            <input type="file" accept="application/json,.json" style="display:none" onchange="importFullBackupJson(this)" />
          </label>
        </div>

        <hr style="border:none;border-top:1px solid var(--outline);margin:14px 0" />

        <div class="row-between" style="margin-bottom:12px">
          <div>
            <strong style="color:var(--secondary)">Voorbeelddata / Boekenplank wissen</strong>
            <div class="muted" style="font-size:0.8rem">Verwijdert alle boeken & notities zodat je met een lege boekenplank start (je platformen blijven bewaard)</div>
          </div>
          <button class="btn btn-sm" style="background:var(--secondary-container);color:var(--on-secondary-container)" onclick="openClearDataConfirmSheet()">🗑️ Wis data</button>
        </div>

        <div class="row-between">
          <div>
            <strong>Voorbeelddata terugzetten</strong>
            <div class="muted" style="font-size:0.8rem">Laad de originele demo-boeken en statistieken opnieuw</div>
          </div>
          <button class="btn btn-tonal btn-sm" onclick="resetDemoData()">Herstel demo</button>
        </div>
      </div>
    </div>
  `;
}

function renderBottomNav() {
  if (state.selectedBookId) return '';
  const q = getQueueCounts();
  const tabs = [
    { id: 'dashboard', icon: '🏠', label: 'Dashboard' },
    { id: 'library', icon: '📚', label: 'Bibliotheek' },
    { id: 'queue', icon: '✍️', label: 'Wachtrij', badge: q.total },
    { id: 'stats', icon: '📊', label: 'Statistieken' },
    { id: 'settings', icon: '⚙️', label: 'Beheer' }
  ];

  return `
    <nav class="bottom-nav">
      <div class="bottom-nav-inner">
        ${tabs.map((t) => `
          <button class="nav-item ${state.activeTab === t.id ? 'active' : ''}" onclick="switchTab('${t.id}')">
            <span class="nav-pill">${t.icon}</span>
            <span>${t.label}</span>
            ${t.badge ? `<span class="nav-badge">${t.badge}</span>` : ''}
          </button>
        `).join('')}
      </div>
    </nav>
  `;
}

function renderApp() {
  document.documentElement.setAttribute('data-theme', state.darkMode ? 'dark' : 'light');
  const root = document.getElementById('app');

  let content = '';
  if (state.selectedBookId) {
    const book = state.books.find((b) => b.id === state.selectedBookId);
    content = book ? renderBookDetail(book) : renderDashboard();
  } else if (state.activeTab === 'dashboard') {
    content = renderDashboard();
  } else if (state.activeTab === 'library') {
    content = renderLibrary();
  } else if (state.activeTab === 'queue') {
    content = renderQueue();
  } else if (state.activeTab === 'stats') {
    content = renderStats();
  } else if (state.activeTab === 'settings') {
    content = renderSettings();
  }

  root.innerHTML = `<main class="app-container">${content}</main>${renderBottomNav()}`;
}

/* ---------------- INTERACTIVE ACTIONS & BOTTOM SHEETS ---------------- */

function closeSheet() {
  if (window.__activeCameraStream) {
    window.__activeCameraStream.getTracks().forEach((t) => t.stop());
    window.__activeCameraStream = null;
  }
  document.getElementById('modal-root').innerHTML = '';
}

function openSheet(innerHtml) {
  document.getElementById('modal-root').innerHTML = `
    <div class="sheet-backdrop" onclick="if(event.target===this) closeSheet()">
      <div class="bottom-sheet">
        <div class="sheet-handle"></div>
        ${innerHtml}
      </div>
    </div>
  `;
}

window.toggleTheme = () => setState((s) => { s.darkMode = !s.darkMode; });
window.switchTab = (tab) => setState((s) => { s.activeTab = tab; s.selectedBookId = null; });
window.setQueueSegment = (seg) => setState((s) => { s.queueSegment = seg; });
window.setLibraryFilter = (f) => setState((s) => { s.libraryFilter = f; });
window.updateLibraryQuery = (val) => { state.libraryQuery = val; renderApp(); };
window.setStatsFilter = (key, val) => setState((s) => { s.statsFilters[key] = val; });

window.openBookDetail = (bookId, subTab) => setState((s) => {
  const b = s.books.find((x) => x.id === bookId);
  s.selectedBookId = bookId;
  s.detailSubTab = subTab || (b && b.isBetaRead ? 'beta' : 'review');
});
window.closeBookDetail = () => setState((s) => { s.selectedBookId = null; });
window.setDetailSubTab = (tab) => setState((s) => { s.detailSubTab = tab; });

window.previewHeroSlider = (bookId, val, total) => {
  const page = Number(val);
  const pct = total > 0 ? Math.round((page / total) * 100) : 0;
  const pctEl = document.getElementById('hero-pct-label');
  const pgEl = document.getElementById('hero-page-label');
  const barEl = document.getElementById('hero-progress-bar');
  if (pctEl) pctEl.textContent = pct + '%';
  if (pgEl) pgEl.textContent = `Pagina ${page} van ${total}`;
  if (barEl) barEl.style.width = pct + '%';
};

window.commitBookProgress = (bookId, val) => {
  const page = Number(val);
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (!b) return;
    b.currentPage = page;
    if (b.pageCount > 0 && page >= b.pageCount) {
      b.workflowStatus = b.isBetaRead ? 'BETA_FEEDBACK' : 'REVIEW_QUEUE';
      b.isPrimaryRead = false;
      showToast(`Uitgelezen! Verplaatst naar ${WORKFLOW_LABELS[b.workflowStatus]}`);
    }
  });
};

window.promoteToPrimary = (bookId) => {
  let bookTitle = '';
  setState((s) => {
    s.books.forEach((b) => {
      if (b.id === bookId) {
        b.workflowStatus = 'READING';
        b.isPrimaryRead = true;
        bookTitle = b.title;
      } else {
        b.isPrimaryRead = false;
      }
    });
  });
  closeSheet();
  showToast(`"${bookTitle}" ingesteld als primair focusboek`);
};

window.unsetPrimaryBook = (bookId) => {
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (b) b.isPrimaryRead = false;
  });
  showToast('Verplaatst naar secundaire leesboeken');
};

window.openPrimaryBookPickerSheet = () => {
  const candidates = state.books.filter((b) =>
    !(b.workflowStatus === 'READING' && b.isPrimaryRead) &&
    ['RECEIVED_TBR', 'READING', 'EXPECTED'].includes(b.workflowStatus)
  );

  if (candidates.length === 0) {
    openSheet(`
      <h3 class="serif" style="font-size:1.3rem;margin-bottom:8px">Kies primair focusboek uit Bibliotheek</h3>
      <p class="muted" style="margin-bottom:16px">Er staan momenteel nog geen boeken op je TBR-plank. Voeg eerst een boek toe of verplaats een boek vanaf je Wishlist naar 'Ontvangen'.</p>
      <div class="btn-row">
        <button class="btn btn-tonal" style="flex:1" onclick="closeSheet(); switchTab('library')">Open Bibliotheek</button>
        <button class="btn btn-primary" style="flex:1" onclick="openAddMethodSheet()">＋ Nieuw boek toevoegen</button>
      </div>
    `);
    return;
  }

  openSheet(`
    <h3 class="serif" style="font-size:1.3rem;margin-bottom:6px">Kies je primaire focusboek</h3>
    <p class="muted" style="margin-bottom:14px">Selecteer een boek uit je Bibliotheek (Ontvangen / TBR of secundair aan het lezen) om op het Dashboard uit te lichten:</p>
    <div class="stack" style="gap:10px">
      ${candidates.map((b) => `
        <div class="card" style="padding:12px 14px;display:flex;gap:12px;align-items:center;cursor:pointer" onclick="promoteToPrimary('${b.id}')">
          ${renderBookCover(b, 50, 76)}
          <div style="flex:1">
            <span class="pill pill-neutral" style="margin-bottom:3px;font-size:0.68rem">${WORKFLOW_LABELS[b.workflowStatus]}</span>
            <div style="font-weight:700">${escapeHtml(b.title)}</div>
            <div class="muted" style="font-size:0.8rem">${escapeHtml([b.authors.join(', '), b.publisher].filter(Boolean).join(' • '))}</div>
          </div>
          <span style="font-weight:700;color:var(--primary);font-size:0.84rem;flex-shrink:0">⭐ Kies</span>
        </div>
      `).join('')}
    </div>
    <div style="margin-top:14px;display:flex;justify-content:space-between">
      <button class="btn btn-tonal btn-sm" onclick="closeSheet(); switchTab('library')">Volledige Bibliotheek →</button>
      <button class="btn btn-outline btn-sm" onclick="closeSheet()">Sluiten</button>
    </div>
  `);
};

window.moveBookToQueue = (bookId) => {
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (!b) return;
    b.currentPage = b.pageCount;
    b.isPrimaryRead = false;
    b.workflowStatus = b.isBetaRead ? 'BETA_FEEDBACK' : 'REVIEW_QUEUE';
  });
  showToast('Boek verplaatst naar wachtrij');
};

window.changeBookStatus = (bookId, status) => {
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (!b) return;
    b.workflowStatus = status;
    if (status !== 'READING') b.isPrimaryRead = false;
  });
  closeSheet();
  showToast(`Status gewijzigd naar ${WORKFLOW_LABELS[status]}`);
};

window.setBookRating = (bookId, stars) => {
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (b) b.rating = stars;
  });
};

window.toggleBookConfidential = (bookId, checked) => {
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (b) b.isConfidential = checked;
  });
};

window.saveDetailNotes = (bookId) => {
  const val = document.getElementById('detail-notes-input')?.value || '';
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (b) b.notes = val;
  });
  showToast('Notities bewaard');
};

window.togglePlatformStatus = (bookId, platformId) => {
  setState((s) => {
    const existing = s.reviewStatuses.find((r) => r.bookId === bookId && r.platformId === platformId);
    if (existing) {
      existing.isPosted = !existing.isPosted;
    } else {
      s.reviewStatuses.push({ bookId, platformId, isPosted: true });
    }
  });
};

/* Bottom Sheet: Quick Note */
window.openQuickNoteSheet = (bookId) => {
  const b = state.books.find((x) => x.id === bookId);
  if (!b) return;
  openSheet(`
    <h3 class="serif" style="font-size:1.3rem;margin-bottom:10px">Leesnotitie — ${escapeHtml(b.title)}</h3>
    <div class="field">
      <label>Quote, invalshoek voor recensie of indruk</label>
      <textarea id="quick-note-ta" rows="4">${escapeHtml(b.notes || '')}</textarea>
    </div>
    <div style="display:flex;justify-content:flex-end;gap:8px">
      <button class="btn btn-tonal" onclick="closeSheet()">Annuleren</button>
      <button class="btn btn-primary" onclick="saveQuickNote('${b.id}')">Opslaan</button>
    </div>
  `);
};

window.saveQuickNote = (bookId) => {
  const val = document.getElementById('quick-note-ta')?.value || '';
  setState((s) => {
    const b = s.books.find((x) => x.id === bookId);
    if (b) b.notes = val;
  });
  closeSheet();
  showToast('Leesnotitie opgeslagen');
};

/* Bottom Sheet: Status Switcher */
window.openStatusChangeSheet = (bookId) => {
  const b = state.books.find((x) => x.id === bookId);
  if (!b) return;
  openSheet(`
    <h3 class="serif" style="font-size:1.3rem;margin-bottom:12px">Verplaats in BookDesk-workflow</h3>
    <div class="stack" style="gap:8px">
      ${Object.entries(WORKFLOW_LABELS).map(([key, label]) => `
        <button class="btn ${b.workflowStatus === key ? 'btn-primary' : 'btn-tonal'}" style="justify-content:space-between;width:100%" onclick="changeBookStatus('${b.id}', '${key}')">
          <span>${label}</span>
          ${b.workflowStatus === key ? '<span>Huidig</span>' : ''}
        </button>
      `).join('')}
    </div>
  `);
};

/* Bottom Sheet: Link Instagram Post */
window.openInstagramLinkerSheet = (bookId) => {
  const b = state.books.find((x) => x.id === bookId);
  if (!b) return;
  openSheet(`
    <h3 class="serif" style="font-size:1.25rem;margin-bottom:6px">Koppel Instagram-post aan "${escapeHtml(b.title)}"</h3>
    <p class="muted" style="margin-bottom:14px">Kies een recente post of Reel zodat BookDesk likes, reacties en saves per recensie bijhoudt:</p>
    <div class="stack" style="gap:10px">
      ${state.recentInstagramPosts.map((p) => `
        <div class="card" style="padding:14px;cursor:pointer" onclick="linkIgPost('${b.id}', '${p.mediaId}')">
          <div style="font-weight:600;margin-bottom:6px">${escapeHtml(p.caption)}</div>
          <div style="font-size:0.8rem;font-weight:700;color:var(--ig-magenta)">♥ ${p.likes} likes &nbsp;•&nbsp; 🔖 ${p.saves} saves &nbsp;•&nbsp; 💬 ${p.comments}</div>
        </div>
      `).join('')}
    </div>
  `);
};

window.linkIgPost = (bookId, mediaId) => {
  const post = state.recentInstagramPosts.find((p) => p.mediaId === mediaId);
  const igPlat = state.platforms.find((p) => p.name.toLowerCase() === 'instagram');
  if (!post || !igPlat) return;
  setState((s) => {
    let st = s.reviewStatuses.find((r) => r.bookId === bookId && r.platformId === igPlat.id);
    if (!st) {
      st = { bookId, platformId: igPlat.id };
      s.reviewStatuses.push(st);
    }
    st.isPosted = true;
    st.externalMediaId = post.mediaId;
    st.caption = post.caption;
    st.likes = post.likes;
    st.comments = post.comments;
    st.saves = post.saves;
  });
  closeSheet();
  showToast(`Instagram-post gekoppeld (${post.saves} saves)`);
};

/* Beta-Read Feedback Actions & Markdown Export */
window.openAddFeedbackSheet = (bookId) => {
  const b = state.books.find((x) => x.id === bookId);
  openSheet(`
    <h3 class="serif" style="font-size:1.25rem;margin-bottom:12px">Correctienotitie toevoegen</h3>
    <div class="field">
      <label>Categorie</label>
      <select id="fb-cat">
        ${Object.entries(FEEDBACK_CATEGORIES).map(([k, v]) => `<option value="${k}">${v.label}</option>`).join('')}
      </select>
    </div>
    <div class="field">
      <label>Hoofdstuk / Pagina</label>
      <input class="input" id="fb-loc" value="p. ${b ? b.currentPage : 1}" />
    </div>
    <div class="field">
      <label>Opmerking voor de auteur</label>
      <textarea id="fb-comment" rows="3" placeholder="Beschrijf de correctie of suggestie..."></textarea>
    </div>
    <div style="display:flex;justify-content:flex-end;gap:8px">
      <button class="btn btn-tonal" onclick="closeSheet()">Annuleren</button>
      <button class="btn btn-primary" onclick="submitBetaFeedback('${bookId}')">Toevoegen</button>
    </div>
  `);
};

window.submitBetaFeedback = (bookId) => {
  const category = document.getElementById('fb-cat').value;
  const location = document.getElementById('fb-loc').value || 'Algemeen';
  const comment = document.getElementById('fb-comment').value.trim();
  if (!comment) return;
  setState((s) => {
    s.betaFeedback.unshift({
      id: 'fb-' + Date.now(),
      bookId,
      category,
      location,
      comment,
      isResolved: false
    });
  });
  closeSheet();
  showToast('Correctienotitie toegevoegd');
};

window.toggleFeedbackResolved = (fbId) => {
  setState((s) => {
    const item = s.betaFeedback.find((f) => f.id === fbId);
    if (item) item.isResolved = !item.isResolved;
  });
};

function buildMarkdownReport(book) {
  const items = state.betaFeedback.filter((f) => f.bookId === book.id);
  const lines = [
    `# Proefleesrapport: ${book.title}`,
    `**Auteur(s):** ${book.authors.join(', ')}`,
    book.isConfidential ? `**Status:** Vertrouwelijk Manuscript (Onder Embargo)` : null,
    `**Aantal opmerkingen:** ${items.length}`,
    '',
    '---',
    ''
  ].filter((x) => x !== null);

  Object.entries(FEEDBACK_CATEGORIES).forEach(([catKey, catInfo]) => {
    const group = items.filter((i) => i.category === catKey);
    if (group.length > 0) {
      lines.push(`## ${catInfo.label} (${group.length})`);
      group.forEach((item) => {
        lines.push(`- [${item.isResolved ? 'x' : ' '}] **${item.location}** — ${item.comment}`);
      });
      lines.push('');
    }
  });
  return lines.join('\n');
}

window.openMarkdownExportSheet = (bookId) => {
  const book = state.books.find((b) => b.id === bookId);
  if (!book) return;
  const md = buildMarkdownReport(book);
  window.__latestMarkdown = md;
  window.__latestMarkdownTitle = book.title;
  openSheet(`
    <h3 class="serif" style="font-size:1.25rem;margin-bottom:10px">Markdown-export voor Auteur</h3>
    <pre class="md-preview">${escapeHtml(md)}</pre>
    <div class="btn-row" style="margin-top:14px">
      <button class="btn btn-tonal" style="flex:1" onclick="copyLatestMarkdown()">📋 Kopieer tekst</button>
      <button class="btn btn-primary" style="flex:1" onclick="downloadLatestMarkdown()">⬇️ Download .md</button>
    </div>
  `);
};

window.copyLatestMarkdown = async () => {
  try {
    await navigator.clipboard.writeText(window.__latestMarkdown || '');
    showToast('Markdown gekopieerd naar klembord!');
  } catch (_) {
    showToast('Gebruik Download .md op dit apparaat');
  }
};

window.downloadLatestMarkdown = () => {
  const blob = new Blob([window.__latestMarkdown || ''], { type: 'text/markdown;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  a.href = url;
  a.download = `proefleesrapport-${(window.__latestMarkdownTitle || 'boek').toLowerCase().replace(/[^a-z0-9]+/g, '-')}.md`;
  a.click();
  URL.revokeObjectURL(url);
  closeSheet();
  showToast('Markdown-rapport gedownload');
};

/* Add Book Methods: Chooser, ISBN Scanner, Live Google Books API Search, Manual */
window.openAddMethodSheet = () => {
  openSheet(`
    <h3 class="serif" style="font-size:1.3rem;margin-bottom:6px">Nieuw boek of manuscript toevoegen</h3>
    <p class="muted" style="margin-bottom:14px">Kies een van de 3 invoermethoden:</p>
    <div class="stack" style="gap:10px">
      <div class="card" style="padding:14px;cursor:pointer" onclick="openIsbnScannerSheet()">
        <strong>📷 1. Scan ISBN-barcode</strong>
        <div class="muted" style="font-size:0.8rem">Gebruik de Chromebook/telefoon-camera of voer een EAN-13 ISBN in.</div>
      </div>
      <div class="card" style="padding:14px;cursor:pointer" onclick="openOnlineSearchSheet()">
        <strong>🔍 2. Zoek in open boekendatabase</strong>
        <div class="muted" style="font-size:0.8rem">Live zoeken op titel of auteur via Google Books API.</div>
      </div>
      <div class="card" style="padding:14px;cursor:pointer" onclick="openManualAddSheet()">
        <strong>📝 3. Handmatig of Proeflees-manuscript</strong>
        <div class="muted" style="font-size:0.8rem">Voor vooruitexemplaren (ARCs) of vertrouwelijke manuscripten onder NDA.</div>
      </div>
    </div>
  `);
};

window.openIsbnScannerSheet = async () => {
  openSheet(`
    <h3 class="serif" style="font-size:1.25rem;margin-bottom:8px">ISBN-Barcode Scanner</h3>
    <div style="background:#000;border-radius:16px;overflow:hidden;position:relative;height:200px;margin-bottom:12px;display:flex;align-items:center;justify-content:center">
      <video id="isbn-video" autoplay playsinline style="width:100%;height:100%;object-fit:cover"></video>
      <div style="position:absolute;width:220px;height:110px;border:2px solid rgba(255,255,255,0.85);border-radius:12px;pointer-events:none"></div>
    </div>
    <div class="field">
      <label>Of typ/scan een ISBN-13 nummer:</label>
      <div style="display:flex;gap:8px">
        <input class="input" id="isbn-input" value="9789025451943" placeholder="Bijv. 9789025451943" />
        <button class="btn btn-primary" onclick="lookupIsbnAndAdd(document.getElementById('isbn-input').value)">Ophalen</button>
      </div>
    </div>
  `);

  try {
    const stream = await navigator.mediaDevices.getUserMedia({ video: { facingMode: 'environment' } });
    window.__activeCameraStream = stream;
    const video = document.getElementById('isbn-video');
    if (video) video.srcObject = stream;

    if ('BarcodeDetector' in window) {
      const detector = new window.BarcodeDetector({ formats: ['ean_13'] });
      const scanLoop = async () => {
        if (!window.__activeCameraStream || !video) return;
        try {
          const codes = await detector.detect(video);
          const hit = codes.find((c) => c.rawValue && (c.rawValue.startsWith('978') || c.rawValue.startsWith('979')));
          if (hit) {
            lookupIsbnAndAdd(hit.rawValue);
            return;
          }
        } catch (_) {}
        requestAnimationFrame(scanLoop);
      };
      requestAnimationFrame(scanLoop);
    }
  } catch (_) {
    // Geen camera of toestemming geweigerd: gebruiker kan direct het ISBN-veld gebruiken
  }
};

window.lookupIsbnAndAdd = async (isbnRaw) => {
  const isbn = (isbnRaw || '').replace(/[^0-9X]/gi, '');
  if (!isbn) return;
  showToast(`Metadata ophalen voor ISBN ${isbn}...`);
  try {
    const res = await fetch(`https://www.googleapis.com/books/v1/volumes?q=isbn:${encodeURIComponent(isbn)}`);
    const data = await res.json();
    const info = data.items?.[0]?.volumeInfo;
    if (info) {
      addImportedBook({
        isbn,
        title: info.title,
        authors: info.authors || ['Onbekende auteur'],
        publisher: info.publisher || 'Onbekende uitgever',
        genre: info.categories?.[0] || 'Literaire Fictie',
        pageCount: info.pageCount || 280,
        coverUrl: info.imageLinks?.thumbnail?.replace('http://', 'https://') || null
      });
      return;
    }
  } catch (_) {}

  addImportedBook({
    isbn,
    title: 'De Avond is Ongemak',
    authors: ['Lucas Rijneveld'],
    publisher: 'Atlas Contact',
    genre: 'Literaire Fictie',
    pageCount: 272,
    coverUrl: null
  });
};

window.openOnlineSearchSheet = () => {
  openSheet(`
    <h3 class="serif" style="font-size:1.25rem;margin-bottom:10px">Zoek in Google Books Database</h3>
    <div style="display:flex;gap:8px;margin-bottom:14px">
      <input class="input" id="gb-query" placeholder="Zoek op titel of auteur (bijv. Griet Op de Beeck)..." onkeydown="if(event.key==='Enter') runGoogleBooksSearch()" />
      <button class="btn btn-primary" onclick="runGoogleBooksSearch()">Zoek</button>
    </div>
    <div id="gb-results" class="stack" style="gap:10px">
      <p class="muted">Voer een titel of auteur in om omslagen en metadata op te halen.</p>
    </div>
  `);
};

window.runGoogleBooksSearch = async () => {
  const q = document.getElementById('gb-query')?.value.trim();
  const container = document.getElementById('gb-results');
  if (!q || !container) return;
  container.innerHTML = `<p class="muted">Bezig met zoeken naar "${escapeHtml(q)}"...</p>`;
  try {
    const res = await fetch(`https://www.googleapis.com/books/v1/volumes?q=${encodeURIComponent(q)}&maxResults=6`);
    const data = await res.json();
    const items = data.items || [];
    window.__gbCandidates = items.map((it) => {
      const info = it.volumeInfo || {};
      return {
        isbn: info.industryIdentifiers?.[0]?.identifier || null,
        title: info.title || 'Zonder titel',
        authors: info.authors || ['Onbekende auteur'],
        publisher: info.publisher || null,
        genre: info.categories?.[0] || 'Fictie',
        pageCount: info.pageCount || 280,
        coverUrl: info.imageLinks?.thumbnail?.replace('http://', 'https://') || null
      };
    });

    if (window.__gbCandidates.length === 0) {
      container.innerHTML = `<p class="muted">Geen resultaten gevonden.</p>`;
      return;
    }

    container.innerHTML = window.__gbCandidates.map((c, idx) => `
      <div class="card" style="padding:12px;display:flex;gap:12px;align-items:center;cursor:pointer" onclick="pickGoogleBookCandidate(${idx})">
        ${renderBookCover({ ...c, coverAccentHex: '#234A38' }, 48, 72)}
        <div style="flex:1">
          <strong>${escapeHtml(c.title)}</strong>
          <div class="muted" style="font-size:0.8rem">${escapeHtml(c.authors.join(', '))} ${c.publisher ? '• ' + escapeHtml(c.publisher) : ''}</div>
        </div>
        <span style="font-weight:700;color:var(--primary);font-size:0.85rem">＋ Toevoegen</span>
      </div>
    `).join('');
  } catch (_) {
    container.innerHTML = `<p class="muted">Netwerk niet bereikbaar — gebruik Handmatige invoer.</p>`;
  }
};

window.pickGoogleBookCandidate = (idx) => {
  const c = window.__gbCandidates?.[idx];
  if (c) addImportedBook(c);
};

function addImportedBook(candidate) {
  setState((s) => {
    s.books.unshift({
      id: 'book-' + Date.now(),
      isbn: candidate.isbn,
      title: candidate.title,
      authors: candidate.authors,
      publisher: candidate.publisher,
      genre: candidate.genre,
      pageCount: candidate.pageCount || 280,
      currentPage: 0,
      coverUrl: candidate.coverUrl,
      coverAccentHex: '#234A38',
      format: 'Paperback',
      sourceType: 'Recensie-exemplaar',
      isBetaRead: false,
      isConfidential: false,
      workflowStatus: 'RECEIVED_TBR',
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      notes: ''
    });
    s.activeTab = 'library';
    s.selectedBookId = null;
  });
  closeSheet();
  showToast(`"${candidate.title}" toegevoegd aan Bibliotheek!`);
}

window.openManualAddSheet = () => {
  openSheet(`
    <h3 class="serif" style="font-size:1.25rem;margin-bottom:12px">Handmatig boek of manuscript toevoegen</h3>
    <div class="field">
      <label>Titel (of werktitel) *</label>
      <input class="input" id="m-title" placeholder="Bijv. De Stilte na de Storm" />
    </div>
    <div class="field">
      <label>Auteur(s) *</label>
      <input class="input" id="m-author" placeholder="Bijv. Lize Spit" />
    </div>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px">
      <div class="field">
        <label>Uitgeverij</label>
        <input class="input" id="m-pub" placeholder="Das Mag" />
      </div>
      <div class="field">
        <label>Genre</label>
        <input class="input" id="m-genre" value="Literaire Fictie" />
      </div>
    </div>
    <div style="display:grid;grid-template-columns:1fr 1fr;gap:10px">
      <div class="field">
        <label>Aantal pagina's</label>
        <input class="input" id="m-pages" type="number" value="320" />
      </div>
      <div class="field">
        <label>Startstatus</label>
        <select id="m-status">
          <option value="RECEIVED_TBR">Ontvangen (TBR)</option>
          <option value="EXPECTED">Verwacht</option>
          <option value="READING">Nu aan het lezen</option>
          <option value="WISHLIST">Wishlist (MS To Do)</option>
        </select>
      </div>
    </div>
    <label style="display:flex;align-items:center;gap:8px;margin:8px 0;font-size:0.88rem;font-weight:600;cursor:pointer">
      <input type="checkbox" id="m-beta" onchange="if(this.checked) document.getElementById('m-nda').checked = true" />
      Proeflees-manuscript (activeert correctienotities & Markdown-export)
    </label>
    <label style="display:flex;align-items:center;gap:8px;margin-bottom:16px;font-size:0.88rem;font-weight:600;cursor:pointer">
      <input type="checkbox" id="m-nda" />
      Vertrouwelijk onder Embargo / NDA
    </label>
    <button class="btn btn-primary" style="width:100%" onclick="submitManualBook()">Opslaan op boekenplank</button>
  `);
};

window.submitManualBook = () => {
  const title = document.getElementById('m-title').value.trim();
  const author = document.getElementById('m-author').value.trim();
  if (!title || !author) {
    showToast('Vul minstens een titel en auteur in');
    return;
  }
  const isBeta = document.getElementById('m-beta').checked;
  const isNda = document.getElementById('m-nda').checked;
  const status = document.getElementById('m-status').value;

  setState((s) => {
    s.books.unshift({
      id: 'book-' + Date.now(),
      isbn: null,
      title,
      authors: author.split(',').map((x) => x.trim()).filter(Boolean),
      publisher: document.getElementById('m-pub').value.trim() || null,
      genre: document.getElementById('m-genre').value.trim() || 'Literaire Fictie',
      pageCount: Number(document.getElementById('m-pages').value) || 300,
      currentPage: 0,
      coverUrl: null,
      coverAccentHex: isBeta ? '#8E2A3A' : '#234A38',
      format: isBeta ? 'Manuscript' : 'Paperback',
      sourceType: isBeta ? 'BETA_READ' : 'Recensie-exemplaar',
      isBetaRead: isBeta,
      isConfidential: isNda,
      workflowStatus: status,
      isPrimaryRead: false,
      rating: null,
      year: '2026',
      notes: '',
      msTodoTaskId: status === 'WISHLIST' ? 'MS-TODO-' + Math.floor(100 + Math.random() * 900) : null
    });
  });
  closeSheet();
  showToast(`"${title}" opgeslagen!`);
};

/* Platform CRUD Management */
window.openPlatformEditorSheet = (platformId) => {
  const existing = state.platforms.find((p) => p.id === platformId);
  openSheet(`
    <h3 class="serif" style="font-size:1.25rem;margin-bottom:12px">${existing ? 'Platform wijzigen' : 'Nieuw publicatieplatform'}</h3>
    <div class="field">
      <label>Naam (bijv. Bol.com, StoryGraph, Substack)</label>
      <input class="input" id="pl-name" value="${escapeHtml(existing?.name || '')}" />
    </div>
    <div class="field">
      <label>Categorie</label>
      <select id="pl-cat">
        ${Object.entries(PLATFORM_CATEGORIES).map(([k, v]) => `<option value="${k}" ${existing?.category === k ? 'selected' : ''}>${v}</option>`).join('')}
      </select>
    </div>
    <div class="field">
      <label>Basis-URL (optioneel)</label>
      <input class="input" id="pl-url" value="${escapeHtml(existing?.baseUrl || '')}" placeholder="https://..." />
    </div>
    <div style="display:flex;justify-content:flex-end;gap:8px">
      <button class="btn btn-tonal" onclick="closeSheet()">Annuleren</button>
      <button class="btn btn-primary" onclick="savePlatform('${existing?.id || ''}')">Opslaan</button>
    </div>
  `);
};

window.savePlatform = (existingId) => {
  const name = document.getElementById('pl-name').value.trim();
  const category = document.getElementById('pl-cat').value;
  const baseUrl = document.getElementById('pl-url').value.trim() || null;
  if (!name) return;

  setState((s) => {
    if (existingId) {
      const p = s.platforms.find((x) => x.id === existingId);
      if (p) { p.name = name; p.category = category; p.baseUrl = baseUrl; }
    } else {
      s.platforms.push({
        id: 'plat-' + Date.now(),
        name,
        category,
        baseUrl,
        isActive: true,
        sortOrder: s.platforms.length + 1
      });
    }
  });
  closeSheet();
  showToast(`Platform "${name}" opgeslagen`);
};

window.archiveOrDeletePlatform = (platformId) => {
  const used = state.reviewStatuses.some((r) => r.platformId === platformId && r.isPosted);
  setState((s) => {
    if (used) {
      const p = s.platforms.find((x) => x.id === platformId);
      if (p) p.isActive = false;
      showToast('Platform gearchiveerd (historische statistieken behouden)');
    } else {
      s.platforms = s.platforms.filter((x) => x.id !== platformId);
      showToast('Ongebruikt platform verwijderd');
    }
  });
};

window.restorePlatform = (platformId) => {
  setState((s) => {
    const p = s.platforms.find((x) => x.id === platformId);
    if (p) p.isActive = true;
  });
  showToast('Platform opnieuw geactiveerd');
};

/* Sync Simulations */
window.syncMicrosoftTodo = () => {
  const openWish = state.books.filter((b) => b.workflowStatus === 'WISHLIST').length;
  showToast(`Microsoft To Do gesynchroniseerd (${openWish} actieve wishlist-boeken)`);
};

window.refreshInstagramSnapshot = () => {
  setState((s) => {
    const last = s.instagramSnapshots[s.instagramSnapshots.length - 1];
    if (last) last.followers += 4;
  });
  showToast('Instagram Graph API bijgewerkt (+4 nieuwe volgers)');
};

window.resetDemoData = () => {
  localStorage.removeItem(STORAGE_KEY);
  state = structuredClone(INITIAL_SEED);
  saveState();
  renderApp();
  showToast('Voorbeelddata hersteld');
};

window.exportFullBackupJson = () => {
  const payload = {
    app: 'BookDesk',
    schemaVersion: 1,
    exportedAt: new Date().toISOString(),
    books: state.books,
    platforms: state.platforms,
    reviewStatuses: state.reviewStatuses,
    betaFeedback: state.betaFeedback,
    instagramSnapshots: state.instagramSnapshots
  };
  const blob = new Blob([JSON.stringify(payload, null, 2)], { type: 'application/json;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  const dateTag = new Date().toISOString().slice(0, 10);
  a.href = url;
  a.download = `bookdesk-backup-${dateTag}.json`;
  a.click();
  URL.revokeObjectURL(url);
  showToast('JSON-back-up gedownload');
};

window.exportBooksCsv = () => {
  const headers = ['Titel', 'Auteurs', 'Uitgeverij', 'Genre', 'ISBN', 'Formaat', 'Status', 'Primair', 'HuidigePagina', 'TotaalPaginas', 'Beoordeling', 'Vertrouwelijk', 'Notities'];
  const csvCell = (val) => `"${String(val ?? '').replace(/"/g, '""')}"`;
  const rows = state.books.map((b) => [
    b.title,
    (b.authors || []).join('; '),
    b.publisher || '',
    b.genre || '',
    b.isbn || '',
    b.format || '',
    WORKFLOW_LABELS[b.workflowStatus] || b.workflowStatus,
    b.isPrimaryRead ? 'Ja' : 'Nee',
    b.currentPage || 0,
    b.pageCount || 0,
    b.rating ?? '',
    b.isConfidential ? 'Ja' : 'Nee',
    b.notes || ''
  ].map(csvCell).join(','));

  const csvContent = '\uFEFF' + [headers.map(csvCell).join(','), ...rows].join('\n');
  const blob = new Blob([csvContent], { type: 'text/csv;charset=utf-8' });
  const url = URL.createObjectURL(blob);
  const a = document.createElement('a');
  const dateTag = new Date().toISOString().slice(0, 10);
  a.href = url;
  a.download = `bookdesk-boekenplank-${dateTag}.csv`;
  a.click();
  URL.revokeObjectURL(url);
  showToast('CSV-boekenplank gedownload');
};

window.importFullBackupJson = (inputEl) => {
  const file = inputEl?.files?.[0];
  if (!file) return;
  const reader = new FileReader();
  reader.onload = () => {
    try {
      const parsed = JSON.parse(String(reader.result || '{}'));
      if (!Array.isArray(parsed.books)) {
        showToast('Ongeldig BookDesk JSON-bestand');
        return;
      }
      setState((s) => {
        s.books = parsed.books;
        if (Array.isArray(parsed.platforms) && parsed.platforms.length > 0) {
          s.platforms = parsed.platforms;
        }
        s.reviewStatuses = Array.isArray(parsed.reviewStatuses) ? parsed.reviewStatuses : [];
        s.betaFeedback = Array.isArray(parsed.betaFeedback) ? parsed.betaFeedback : [];
        if (Array.isArray(parsed.instagramSnapshots) && parsed.instagramSnapshots.length > 0) {
          s.instagramSnapshots = parsed.instagramSnapshots;
        }
        s.selectedBookId = null;
      });
      showToast(`Back-up hersteld (${parsed.books.length} boeken geïmporteerd)`);
    } catch (_) {
      showToast('Kon JSON-bestand niet lezen');
    }
  };
  reader.readAsText(file);
};

window.openClearDataConfirmSheet = () => {
  openSheet(`
    <h3 class="serif" style="font-size:1.3rem;margin-bottom:8px">Voorbeelddata & boekenplank wissen?</h3>
    <p class="muted" style="margin-bottom:16px">
      Hiermee verwijder je alle huidige boeken (${state.books.length}), recensiestatussen en proefleesnotities zodat je met een <strong>volledig schone boekenplank</strong> kunt starten. Je ingestelde publicatieplatformen blijven gewoon bewaard.
    </p>
    <div class="btn-row">
      <button class="btn btn-tonal" style="flex:1" onclick="closeSheet()">Annuleren</button>
      <button class="btn" style="flex:1.2;background:var(--secondary);color:var(--on-secondary)" onclick="confirmClearAllBooks()">🗑️ Ja, wis alle boeken</button>
    </div>
  `);
};

window.confirmClearAllBooks = () => {
  setState((s) => {
    s.books = [];
    s.reviewStatuses = [];
    s.betaFeedback = [];
    s.selectedBookId = null;
  });
  closeSheet();
  showToast('Voorbeelddata gewist — je boekenplank is nu leeg!');
};

// Initial render
renderApp();
