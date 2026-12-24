(function () {
  'use strict';

  var domains = { E: '환경경영', S: '사회적 가치', G: '지배구조', all: 'ESG' };
  var pageSize = 10;

  function normalize(value) {
    return String(value || '').normalize('NFKC').replace(/[\s·ㆍ]+/g, '').toLocaleLowerCase('ko-KR');
  }

  function selectDocuments(documents, domain, keyword) {
    var query = normalize(keyword);
    return documents.filter(function (item) {
      return (domain === 'all' || item.domain === domain) && (!query || normalize(item.title).indexOf(query) !== -1);
    });
  }

  function getPage(documents, requestedPage, size) {
    var pages = Math.ceil(documents.length / size);
    var page = Math.max(1, Math.min(requestedPage, pages || 1));
    return { page: page, pages: pages, items: documents.slice((page - 1) * size, page * size) };
  }

  function pdfHref(value, base) {
    try {
      var url = new URL(value, base);
      return /^(https?:|file:)$/.test(url.protocol) && /\.pdf$/i.test(url.pathname) ? url.href : null;
    } catch (error) {
      return null;
    }
  }

  if (typeof module !== 'undefined' && module.exports) {
    module.exports = { selectDocuments: selectDocuments, getPage: getPage, pdfHref: pdfHref };
  }
  if (typeof document === 'undefined') return;

  var root = document.getElementById('esg-disclosure');
  if (!root) return;
  var configuredDomain = root.getAttribute('data-esg-domain') || 'E';
  var state = { domain: domains[configuredDomain] ? configuredDomain : 'E', keyword: '', page: 1 };
  var tabList = root.querySelector('[role="tablist"]');
  var tabs = Array.from(tabList.querySelectorAll('[data-esg-tab]'));
  var panel = document.getElementById('ems-disclosure-results');
  var rows = document.getElementById('ems-disclosure-rows');
  var pagination = document.getElementById('ems-disclosure-pagination');
  var form = document.getElementById('ems-disclosure-search');
  var keywordInput = document.getElementById('ems-search-keyword');
  var status = document.getElementById('ems-disclosure-status');

  var documents = Array.from(rows.querySelectorAll('tr[data-esg-document]')).map(function (row) {
    return { domain: row.getAttribute('data-esg-domain'), title: row.querySelector('.ems-disclosure__document').textContent, row: row };
  });
  var emptyRow = document.createElement('tr');
  emptyRow.className = 'ems-disclosure__empty-row';
  var emptyCell = document.createElement('td');
  emptyCell.colSpan = 4;
  emptyRow.appendChild(emptyCell);
  rows.appendChild(emptyRow);

  function render() {
    var label = domains[state.domain];
    root.setAttribute('data-esg-domain', state.domain);
    panel.setAttribute('aria-labelledby', 'esg-tab-' + state.domain);
    tabs.forEach(function (tab) {
      var selected = tab.getAttribute('data-esg-tab') === state.domain;
      tab.setAttribute('aria-selected', String(selected));
      tab.tabIndex = selected ? 0 : -1;
    });
    var matches = selectDocuments(documents, state.domain, state.keyword);
    var result = getPage(matches, state.page, pageSize);
    state.page = result.page;
    pagination.replaceChildren();
    document.getElementById('ems-disclosure-domain').textContent = label;
    document.getElementById('ems-disclosure-caption').textContent = label + ' 자료 목록: 분류, 제목, 등록일, 다운로드';
    form.setAttribute('aria-label', label + ' 자료 검색');
    pagination.setAttribute('aria-label', label + ' 자료 목록 페이지');
    var visibleRows = new Set(result.items.map(function (item) { return item.row; }));
    documents.forEach(function (item) { item.row.hidden = !visibleRows.has(item.row); });
    emptyRow.hidden = result.items.length > 0;
    emptyCell.textContent = state.keyword ? '검색 결과가 없습니다.' : '등록된 자료가 없습니다.';
    pagination.hidden = result.pages < 2;
    for (var page = 1; page <= result.pages; page += 1) {
      var button = document.createElement('button');
      button.type = 'button';
      button.className = 'ems-disclosure__page';
      button.setAttribute('data-page', String(page));
      button.setAttribute('aria-label', String(page) + '페이지');
      if (page === state.page) button.setAttribute('aria-current', 'page');
      button.textContent = String(page);
      pagination.appendChild(button);
    }
    status.textContent = label + ' 자료 ' + matches.length + '건' + (result.pages ? ', ' + state.page + '/' + result.pages + '페이지' : '');
  }

  function selectTab(tab) {
    state.domain = tab.getAttribute('data-esg-tab');
    state.keyword = '';
    state.page = 1;
    keywordInput.value = '';
    render();
  }

  tabList.addEventListener('click', function (event) {
    var tab = event.target.closest('[data-esg-tab]');
    if (tab) selectTab(tab);
  });
  tabList.addEventListener('keydown', function (event) {
    var index = tabs.indexOf(event.target);
    if (index < 0 || !['ArrowLeft', 'ArrowRight', 'Home', 'End'].includes(event.key)) return;
    event.preventDefault();
    if (event.key === 'Home') index = 0;
    else if (event.key === 'End') index = tabs.length - 1;
    else index = (index + (event.key === 'ArrowRight' ? 1 : -1) + tabs.length) % tabs.length;
    selectTab(tabs[index]);
    tabs[index].focus();
  });

  form.addEventListener('submit', function (event) {
    event.preventDefault();
    state.keyword = keywordInput.value;
    state.page = 1;
    render();
  });
  pagination.addEventListener('click', function (event) {
    var button = event.target.closest('button[data-page]');
    if (!button) return;
    state.page = Number(button.getAttribute('data-page'));
    render();
    pagination.querySelector('[aria-current="page"]').focus();
  });

  form.hidden = false;
  render();
})();
