// 노벨리더: 소설과 무관한 화면 요소를 숨긴다. 여러 번 실행돼도 안전하다.
(function () {
  var CSS = [
    '*,*::before,*::after{animation:none!important;transition:none!important}',
    // 상단 탭(플러스·랭킹·내서재)은 양 끝으로 벌리지 않고 가운데로 모은다
    '.top_nav{justify-content:center!important;gap:44px!important}',
    // 메인 상단 회전 배너, 진행중 이벤트 배너
    '.main-slide-banner,#main_event_banner_swiper',
    // 하단 바 가운데 동그란 이벤트 캐릭터
    ',.bt-nv-menu.event,a[href*="nav_bottombnr"]',
    // 플러스·자유 등 목록 화면 위아래 배너
    // 홈 편집 묶음: PD 추천픽, 노벨PICK 모아보기, 우수 리뷰
    ',.pd-pick-section,[id^="main_curation_swiper"],#theme_pick_curation,#review_curation_swiper,.review-section,#trial_emoticon_modal',
    // 옆 메뉴 보상 항목(출석·일일퀘스트·교환소·이벤트), 선물 아이콘
    ',a[href*="/event/day_quest"],a[href*="/event/attendance"],a[href*="/coin_exchange"],a[href*="/page_events"]',
    ',.sidemenu-link-grid,a[href*="free_ticket"],.header-gift,.in-float-gift',
    // 맨 아래 사이트 정보, 움직이는 등급 뱃지
    ',footer,img[src*="/img/new/icon/"][src$=".gif"]',
    // 랭킹의 자유 탭, 검색의 소설/웹툰 전환·추천 작품, 선물 아이콘(어느 머리말이든)
    ',a[href*="/top100/freestory"],.change-btn,.rand-lists,.sbm-icon-menu:has(img[src*="gift"])',
    // 뷰어: 떠 있는 노벨챗 말풍선 배너, 아래쪽 배너, 노벨챗 플링 보너스
    ',.viewer-floating-banner,.bottom_banner_wrapper,.novelchat_ticket',
    // 소설 상세: 채팅 추천 버튼, 작가티콘
    ',.btn-chat-recommend,#writer_emoticon',
    ',#plus-top-banner,#plus-bottom-banner,#bottom-swiper-banner,.novellist-swiper-banner,.swiper-banner-wrap',
    // 노벨챗(챗플)
    ',.chatple-card-list,[class*=chatple],[class*=novelchat]',
    // 움직이는 그림(로티), 앱 설치 안내
    ',dotlottie-player,lottie-player,.sidemenu-lottie,#modal_app_download',
    // 뺀 메뉴로 가는 링크: 웹툰·북·노벨챗·게임·아레나·굿즈·이모티콘
    // 홈·자유 탭(앱은 플러스로 시작)
    ',.top_nav a[href="/freestory"],.top_nav a[href^="/freestory"]',
    ',a[href*="comic"],a[href*="webtoon"],a[href*="book.novelpia"],a[href*="chatple"],a[href*="chat.novelpia"]',
    ',a[href*="/novel_game"],a[href*="/arena"],a[href*="novelgoods"],a[href*="openstore"]',
    ',.sidemenu-benefit-btn',
    '{display:none!important}'
  ].join('');

  function ensureStyle() {
    var root = document.head || document.documentElement;
    if (!root || document.getElementById('nl-style')) return;
    var st = document.createElement('style');
    st.id = 'nl-style';
    st.textContent = CSS;
    root.appendChild(st);
  }

  function hide(el) { if (el) el.style.setProperty('display', 'none', 'important'); }
  var NAV_WORDS = ['홈', '자유', '채팅', '노벨챗', '웹툰', '북', '노벨북', '앤드북스', '놀이터', '굿즈샵', '이모티콘', '리뷰/팬아트', '아레나'];

  function sweep() {
    ensureStyle();
    // 노벨챗 카드 묶음은 제목까지 통째로
    document.querySelectorAll('.chatple-card-list').forEach(function (l) {
      hide(l.closest('section') || l.parentElement);
    });
    // 하단 바·상단 탭·옆 메뉴에서 뺀 메뉴 글자
    document.querySelectorAll('#bottom-nav-bar *, .top_nav *, #m-sidemenu *, header *').forEach(function (el) {
      if (el.children.length > 3) return;
      var t = (el.textContent || '').trim();
      if (NAV_WORDS.indexOf(t) >= 0) hide(el.closest('.bt-nv,.bt-nv-menu,li,a,button') || el);
    });
    // 출석·퀘스트 링크만 든 옆 메뉴 줄은 줄째로
    document.querySelectorAll('#m-sidemenu li').forEach(function (li) {
      var a = li.querySelector('a');
      if (a && /day_quest|attendance|coin_exchange|page_events|book\.novelpia/.test(a.getAttribute('href') || '')) hide(li);
    });
    document.querySelectorAll('.sidemenu-benefit-name').forEach(function (n) {
      if (/노벨챗|챗/.test(n.textContent)) hide(n.parentElement);
    });
    // 운영 배너 이미지(/upload/banner/)가 든 슬라이드는 어느 화면이든 통째로
    document.querySelectorAll('img[src*="/upload/banner/"],img[data-src*="/upload/banner/"]').forEach(function (img) {
      hide(img.closest('.swiper-container,.swiper,[class*=banner],[class*=bnr]') || img.parentElement);
    });
    // 원본 PNG 표지는 WebP판 주소로 바꿔 받는다(캐시도 된다). 표지만: 소설 속 삽화는 WebP판이 없다(403)
    document.querySelectorAll('img[src*="/imagebox/cover/"][src$="_ori.file"],img[data-src*="/imagebox/cover/"][data-src$="_ori.file"]').forEach(function (img) {
      ['src', 'data-src'].forEach(function (a) {
        var v = img.getAttribute(a);
        if (v && /_ori\.file$/.test(v)) img.setAttribute(a, v.replace(/_ori\.file$/, '_ori.wimg'));
      });
    });
    // 어디에 있든 글자만으로 찾는 버튼: 작가티콘, 이벤트 공지 띠
    document.querySelectorAll('body *').forEach(function (el) {
      if (el.children.length > 2) return;
      var t = (el.textContent || '').trim();
      if (t === '작가티콘') hide(el.closest('a,button') || el);
      else if (t === '공지' && el.parentElement && /이벤트/.test(el.parentElement.textContent)) {
        var bar = el.parentElement;
        if (bar.parentElement && bar.parentElement.children.length <= 2) bar = bar.parentElement;
        hide(bar);
      }
    });
    // 선물 그림이 든 버튼은 감싼 링크·칸까지
    document.querySelectorAll('img[src*="gift"]').forEach(function (img) {
      if (img.closest('#m-sidemenu')) return;
      hide(img.closest('a,button,.sbm-icon-menu,.header-gift') || img);
    });
    // 소설 상세의 '우수 리뷰' 칸은 제목까지
    document.querySelectorAll('.review-box-content').forEach(function (el) {
      var p = el;
      while (p.parentElement && p.textContent.indexOf('우수 리뷰') < 0) p = p.parentElement;
      if (p !== document.body) hide(p);
    });
    // 화면 전체를 덮는 장식용 캔버스(폭죽 등)
    document.querySelectorAll('canvas').forEach(function (c) {
      var s = getComputedStyle(c);
      if (s.position === 'fixed' && s.pointerEvents === 'none') hide(c);
    });
    // 남은 슬라이드(작품 큐레이션)는 저절로 돌지 않게
    document.querySelectorAll('.swiper-container-initialized').forEach(function (e) {
      try { if (e.swiper && e.swiper.autoplay && e.swiper.autoplay.running) e.swiper.autoplay.stop(); } catch (x) {}
    });
  }

  sweep();
  if (window.__nlObserver) return;
  var q = 0;
  window.__nlObserver = new MutationObserver(function () {
    if (q) return;
    q = setTimeout(function () { q = 0; sweep(); }, 200);
  });
  window.__nlObserver.observe(document, { childList: true, subtree: true });
})();
