/* ISO 37001 · 37301: 영상 제어 및 인증서 보기 */
(() => {
  'use strict';

  const root = document.querySelector('.iso-cert');
  const video = root.querySelector('.iso-production-video');
  if (video) {
    const toggle = root.querySelector('.iso-video-toggle');
    const reduceMotion = matchMedia('(prefers-reduced-motion: reduce)').matches;
    let userPaused = false;
    const playVideo = () => video.play().catch(() => {});
    const updateVideoButton = () => {
      toggle.textContent = video.paused ? '영상 재생' : '일시정지';
      toggle.setAttribute('aria-pressed', String(!video.paused));
    };
    video.muted = true;
    video.controls = false;
    toggle.hidden = false;
    video.addEventListener('play', updateVideoButton);
    video.addEventListener('pause', updateVideoButton);
    toggle.addEventListener('click', () => {
      if (video.paused) {
        userPaused = false;
        playVideo();
      } else {
        userPaused = true;
        video.pause();
      }
    });
    const observer = new IntersectionObserver(([entry]) => {
      if (entry.intersectionRatio < 0.2) video.pause();
      else if (!reduceMotion && !userPaused) playVideo();
    }, { threshold: 0.2 });
    observer.observe(video);
  }
  const dialog = root.querySelector('#iso-lightbox');
  if (typeof dialog.showModal !== 'function') return; // 링크로 원본 인증서를 열 수 있습니다.

  const image = dialog.querySelector('#iso-dialog-image');
  const title = dialog.querySelector('#iso-dialog-title');
  const caption = dialog.querySelector('#iso-dialog-caption');
  const scrollArea = dialog.querySelector('.iso-dialog-scroll');
  const pageButtons = [...dialog.querySelectorAll('[data-page]')];
  const documents = [
    { file: 1, label: '국문 인증서' },
    { file: 3, label: '국문 부속서' },
    { file: 2, label: 'English certificate' },
    { file: 4, label: 'English appendix' }
  ];
  let standard = '';
  let currentPage = 0;
  let opener;

  function showPage(index) {
    currentPage = (index + documents.length) % documents.length;
    const document = documents[currentPage];
    image.src = `https://image.edaymall.com/images/mail/news/dcf/dcf2022/html/img/R&D/iso37001_37301/iso${standard}-certificate-${document.file}.jpg`;
    image.alt = `ISO ${standard} ${document.label}`;
    title.textContent = `ISO ${standard} 인증서`;
    caption.textContent = `${image.alt} · ${currentPage + 1} / ${documents.length}`;
    pageButtons.forEach((button, i) => button.setAttribute('aria-pressed', String(i === currentPage)));
    scrollArea.scrollTop = 0;
  }

  root.querySelectorAll('[data-certificate]').forEach(link => {
    link.addEventListener('click', event => {
      event.preventDefault();
      standard = link.dataset.certificate;
      opener = link;
      showPage(0);
      dialog.showModal();
    });
  });
  pageButtons.forEach(button => button.addEventListener('click', () => showPage(Number(button.dataset.page))));
  dialog.querySelectorAll('[data-direction]').forEach(button => {
    button.addEventListener('click', () => showPage(currentPage + Number(button.dataset.direction)));
  });
  dialog.querySelector('.iso-dialog-close').addEventListener('click', () => dialog.close());
  dialog.addEventListener('click', event => {
    if (event.target === dialog) {
      const bounds = dialog.getBoundingClientRect();
      if (event.clientX < bounds.left || event.clientX > bounds.right || event.clientY < bounds.top || event.clientY > bounds.bottom) dialog.close();
    }
  });
  dialog.addEventListener('keydown', event => {
    if (event.key === 'ArrowLeft' || event.key === 'ArrowRight') {
      event.preventDefault();
      showPage(currentPage + (event.key === 'ArrowRight' ? 1 : -1));
    }
  });
  dialog.addEventListener('close', () => opener?.focus({ preventScroll: true }));
})();
