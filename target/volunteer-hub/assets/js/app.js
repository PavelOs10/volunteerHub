/* =============================================
   VolunteerHub — клиентский JS
   =============================================
   Сгруппировано по разделам:
     1. Toast auto-hide
     2. User dropdown
     3. Accordion
     4. Reveal-on-scroll
     5. Animated counters
     6. News likes (AJAX)
     7. WebSocket чат
     8. Leaflet карта
     9. Календарь событий
    10. Вспомогательные helpers
   ============================================= */

(function () {
    'use strict';

    /* 1 ─── TOAST AUTO-HIDE ───────────────────────── */
    document.querySelectorAll('.toast[data-autohide]').forEach(t => {
        setTimeout(() => { t.style.transition = 'opacity .4s'; t.style.opacity = '0'; }, 4500);
        setTimeout(() => t.remove(), 5000);
    });

    /* 2 ─── USER DROPDOWN ─────────────────────────── */
    window.toggleUserMenu = function (e) {
        e.stopPropagation();
        document.getElementById('userDropdown')?.classList.toggle('open');
    };
    document.addEventListener('click', () => {
        document.getElementById('userDropdown')?.classList.remove('open');
    });

    /* 3 ─── ACCORDION (класс .acc-head внутри .acc-item) ─ */
    document.querySelectorAll('.acc-item > .acc-head').forEach(head => {
        head.addEventListener('click', () => {
            head.parentElement.classList.toggle('acc-open');
        });
    });

    /* 4 ─── REVEAL ON SCROLL ──────────────────────── */
    const io = new IntersectionObserver(entries => {
        entries.forEach(en => {
            if (en.isIntersecting) {
                en.target.classList.add('in');
                io.unobserve(en.target);
            }
        });
    }, { rootMargin: '0px 0px -80px 0px', threshold: .05 });

    let revealIndex = 0;
    document.querySelectorAll('.reveal').forEach(el => {
        el.style.transitionDelay = (Math.min(revealIndex++, 10) * 60) + 'ms';
        io.observe(el);
    });

    /* 5 ─── ANIMATED COUNTERS ─────────────────────── */
    const counterIO = new IntersectionObserver(entries => {
        entries.forEach(en => {
            if (!en.isIntersecting) return;
            const el = en.target;
            const target = parseInt(el.dataset.count, 10) || 0;
            const duration = 1500;
            const start = performance.now();
            function tick(now) {
                const t = Math.min((now - start) / duration, 1);
                const eased = 1 - Math.pow(1 - t, 3);
                el.textContent = formatNum(Math.floor(eased * target));
                if (t < 1) requestAnimationFrame(tick);
                else       el.textContent = formatNum(target);
            }
            requestAnimationFrame(tick);
            counterIO.unobserve(el);
        });
    });
    document.querySelectorAll('[data-count]').forEach(el => counterIO.observe(el));

    function formatNum(n) {
        return n.toString().replace(/\B(?=(\d{3})+(?!\d))/g, ' ');
    }

    /* 6 ─── NEWS LIKES (AJAX) ─────────────────────── */
    window.toggleLike = function (btn) {
        const id = btn.dataset.id;
        const ctx = inferContextPath();
        fetch(ctx + '/news/like', {
            method: 'POST',
            headers: { 'Content-Type': 'application/x-www-form-urlencoded' },
            body: 'newsId=' + encodeURIComponent(id)
        })
        .then(r => {
            if (r.status === 401 || r.status === 0 || r.redirected) {
                location.href = ctx + '/login';
                throw new Error('unauth');
            }
            return r.json();
        })
        .then(data => {
            btn.querySelector('.cnt').textContent = data.count;
            btn.classList.toggle('liked', data.liked === 1);
        })
        .catch(err => { if (err.message !== 'unauth') console.warn(err); });
    };

    /* 7 ─── WEBSOCKET ЧАТ ────────────────────────── */
    if (window.__CHAT) {
        const cfg = window.__CHAT;
        const msgs = document.getElementById('chatMessages');
        const input = document.getElementById('chatInput');
        const online = document.getElementById('onlineCount');
        let ws;
        function connect() {
            ws = new WebSocket(cfg.wsUrl);
            ws.onopen  = () => { if (online) online.textContent = 'подключаемся...'; };
            ws.onmessage = ev => {
                const data = JSON.parse(ev.data);
                if (data.online && online) online.textContent = data.online + ' онлайн';

                if (data.type === 'system') {
                    appendSystem(data.text, data.time);
                } else if (data.type === 'msg') {
                    appendMsg(data);
                }
                msgs.scrollTop = msgs.scrollHeight;
            };
            ws.onclose = () => setTimeout(connect, 3000);
        }
        function appendMsg(data) {
            const el = document.createElement('div');
            el.className = 'chat-msg' + (data.userId === cfg.myId ? ' chat-msg-me' : '');
            el.innerHTML =
                '<span class="avatar avatar-sm">' + escape(data.username.charAt(0)) + '</span>' +
                '<div>' +
                '  <div class="chat-msg-head"><strong>' + escape(data.username) + '</strong><small>' + escape(data.time) + '</small></div>' +
                '  <div class="chat-msg-text">' + escape(data.text) + '</div>' +
                '</div>';
            msgs.appendChild(el);
        }
        function appendSystem(text, time) {
            const el = document.createElement('div');
            el.className = 'chat-msg-system';
            el.textContent = text + (time ? ' · ' + time : '');
            msgs.appendChild(el);
        }
        window.sendChat = function (e) {
            e.preventDefault();
            const txt = input.value.trim();
            if (!txt || !ws || ws.readyState !== 1) return false;
            ws.send(txt);
            input.value = '';
            return false;
        };
        msgs.scrollTop = msgs.scrollHeight;
        connect();
    }

    /* 8 ─── LEAFLET КАРТА ─────────────────────────── */
    if (window.__MAP && typeof L !== 'undefined') {
        const map = L.map('map').setView([57.75, 50.0], 4);
        L.tileLayer('https://{s}.tile.openstreetmap.org/{z}/{x}/{y}.png', {
            attribution: '© OpenStreetMap', maxZoom: 18
        }).addTo(map);

        const greenIcon = L.divIcon({
            className: 'vh-marker',
            html: '<div style="width:34px;height:34px;background:linear-gradient(135deg,#22c55e,#0ea5e9);border-radius:50% 50% 50% 0;transform:rotate(-45deg);border:3px solid white;box-shadow:0 4px 14px rgba(34,197,94,.5)"></div>',
            iconSize: [34, 34], iconAnchor: [17, 34]
        });
        const orangeIcon = L.divIcon({
            className: 'vh-marker',
            html: '<div style="width:34px;height:34px;background:linear-gradient(135deg,#f59e0b,#ef4444);border-radius:50% 50% 50% 0;transform:rotate(-45deg);border:3px solid white;box-shadow:0 4px 14px rgba(245,158,11,.5)"></div>',
            iconSize: [34, 34], iconAnchor: [17, 34]
        });

        fetch(window.__MAP.jsonUrl)
            .then(r => r.json())
            .then(markers => {
                const bounds = [];
                markers.forEach(m => {
                    const icon = m.type === 'project' ? greenIcon : orangeIcon;
                    const marker = L.marker([m.lat, m.lng], { icon }).addTo(map);
                    let html = '<div class="marker-popup">';
                    html += '<h4>' + escape(m.title) + '</h4>';
                    if (m.subtitle) html += '<p><small>' + escape(m.subtitle) + '</small></p>';
                    if (m.location) html += '<p>📍 ' + escape(m.location) + '</p>';
                    if (m.type === 'project') html += '<p>Собрано: <strong>' + m.progress + '%</strong></p>';
                    if (m.type === 'event' && m.xp) html += '<p>🎁 +' + m.xp + ' XP</p>';
                    html += '<a href="' + m.url + '">Подробнее →</a>';
                    html += '</div>';
                    marker.bindPopup(html);
                    bounds.push([m.lat, m.lng]);
                });
                if (bounds.length) map.fitBounds(bounds, { padding: [40, 40], maxZoom: 10 });
            })
            .catch(err => console.warn('Map load failed:', err));
    }

    /* 9 ─── КАЛЕНДАРЬ СОБЫТИЙ ─────────────────────── */
    if (window.__EVENTS) {
        const today = new Date();
        let cy = today.getFullYear(), cm = today.getMonth() + 1;
        const MONTHS = ['Январь','Февраль','Март','Апрель','Май','Июнь','Июль','Август','Сентябрь','Октябрь','Ноябрь','Декабрь'];
        const DAYS = ['Пн','Вт','Ср','Чт','Пт','Сб','Вс'];

        function renderCal() {
            const title = document.getElementById('calTitle');
            const grid = document.getElementById('calGrid');
            if (!title || !grid) return;
            title.textContent = MONTHS[cm - 1] + ' ' + cy;
            grid.innerHTML = '';

            DAYS.forEach(d => {
                const el = document.createElement('div');
                el.className = 'cal-day-name';
                el.textContent = d;
                grid.appendChild(el);
            });

            const first = new Date(cy, cm - 1, 1);
            let pad = first.getDay() - 1;
            if (pad < 0) pad = 6;
            for (let i = 0; i < pad; i++) {
                const e = document.createElement('div');
                e.className = 'cal-day empty';
                grid.appendChild(e);
            }
            const daysIn = new Date(cy, cm, 0).getDate();
            for (let d = 1; d <= daysIn; d++) {
                const cell = document.createElement('div');
                cell.className = 'cal-day';
                const evs = window.__EVENTS.filter(ev => ev.year === cy && ev.month === cm && ev.day === d);
                if (evs.length) {
                    cell.classList.add('has-event');
                    cell.innerHTML = '<strong>' + d + '</strong>' +
                                      evs.slice(0, 2).map(e => '<span class="cal-event-label">' + escape(e.title) + '</span>').join('');
                } else {
                    cell.textContent = d;
                }
                grid.appendChild(cell);
            }
        }
        window.calPrev = function () { if (--cm < 1) { cm = 12; cy--; } renderCal(); };
        window.calNext = function () { if (++cm > 12) { cm = 1; cy++; } renderCal(); };
        window.switchView = function (mode) {
            document.getElementById('view-list').style.display = mode === 'list' ? '' : 'none';
            document.getElementById('view-cal').style.display  = mode === 'cal'  ? '' : 'none';
            document.querySelectorAll('.view-toggle .btn').forEach((b, i) => b.classList.toggle('active', (i === 0 && mode === 'list') || (i === 1 && mode === 'cal')));
            if (mode === 'cal') renderCal();
        };
    }

    /* 10 ─── HELPERS ─────────────────────────────── */
    function inferContextPath() {
        // Определяем context path из первой ссылки навигации
        const a = document.querySelector('.main-nav a[href]');
        if (!a) return '';
        const url = new URL(a.href);
        const m = url.pathname.match(/^(\/[^/]+)?\//);
        if (!m) return '';
        // pathname начинается с /ctx/page → ctx = все до последнего сегмента
        const parts = url.pathname.split('/').filter(Boolean);
        if (parts.length <= 1) return '';
        return '/' + parts[0];
    }

    function escape(s) {
        if (s == null) return '';
        return String(s).replace(/[&<>"']/g, c => ({
            '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
        }[c]));
    }
})();
