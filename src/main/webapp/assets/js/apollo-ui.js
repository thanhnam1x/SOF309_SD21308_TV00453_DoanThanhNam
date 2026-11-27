/**
 * Apollo Clinic - Global UI/UX Enhancement Suite
 * 1. Auto Show/Hide Password Toggle + Password Strength Meter
 * 2. Floating Toast Notification System
 * 3. Branded Bootstrap Confirm Modal (replaces native confirm())
 * 4. Anti-Double-Submit Form Loading State
 * 5. One-Click Copy to Clipboard
 * 6. Live Table Search / Instant Filter
 */
(function () {
    'use strict';

    const ApolloUI = {
        toast(message, type = 'success', duration = 4200) {
            const container = document.getElementById('apolloToastContainer');
            if (!container || !message) return;

            const iconMap = {
                success: 'bi-check-circle-fill text-success',
                danger: 'bi-exclamation-octagon-fill text-danger',
                warning: 'bi-exclamation-triangle-fill text-warning',
                info: 'bi-info-circle-fill text-primary'
            };
            const borderMap = {
                success: 'border-success',
                danger: 'border-danger',
                warning: 'border-warning',
                info: 'border-primary'
            };

            const toastEl = document.createElement('div');
            toastEl.className = 'toast toast-apollo align-items-center bg-white border-0 border-start border-4 ' +
                (borderMap[type] || borderMap.info) + ' shadow-lg mb-2';
            toastEl.setAttribute('role', 'alert');
            toastEl.setAttribute('aria-live', 'assertive');
            toastEl.setAttribute('aria-atomic', 'true');

            toastEl.innerHTML =
                '<div class="d-flex align-items-center p-3">' +
                    '<i class="bi ' + (iconMap[type] || iconMap.info) + ' fs-5 me-2 flex-shrink-0"></i>' +
                    '<div class="toast-body p-0 fw-medium text-dark small flex-grow-1"></div>' +
                    '<button type="button" class="btn-close ms-2 flex-shrink-0" data-bs-dismiss="toast" aria-label="Đóng"></button>' +
                '</div>';
            toastEl.querySelector('.toast-body').textContent = message;
            container.appendChild(toastEl);

            if (window.bootstrap && bootstrap.Toast) {
                const bsToast = new bootstrap.Toast(toastEl, { delay: duration });
                bsToast.show();
                toastEl.addEventListener('hidden.bs.toast', () => toastEl.remove());
            } else {
                toastEl.classList.add('show');
                setTimeout(() => toastEl.remove(), duration);
            }
        }
    };

    window.ApolloUI = ApolloUI;

    /* 1. Auto Show/Hide Password Toggle */
    function initPasswordToggles() {
        document.querySelectorAll('input[type="password"]:not([data-no-toggle])').forEach((input) => {
            if (input.dataset.toggleAttached === 'true') return;
            input.dataset.toggleAttached = 'true';

            let group = input.closest('.input-group');
            if (!group) {
                group = document.createElement('div');
                group.className = 'input-group';
                input.parentNode.insertBefore(group, input);
                group.appendChild(input);
            }

            const btn = document.createElement('button');
            btn.type = 'button';
            btn.className = 'btn btn-outline-secondary password-toggle-btn px-3';
            btn.title = 'Hiện / Ẩn mật khẩu';
            btn.tabIndex = -1;
            btn.innerHTML = '<i class="bi bi-eye"></i>';

            btn.addEventListener('click', () => {
                const isPwd = input.type === 'password';
                input.type = isPwd ? 'text' : 'password';
                btn.innerHTML = isPwd ? '<i class="bi bi-eye-slash text-primary"></i>' : '<i class="bi bi-eye"></i>';
            });

            group.appendChild(btn);
        });
    }

    /* 2. Password Strength Meter & Match Check */
    function initPasswordStrength() {
        document.querySelectorAll('input[data-strength-meter]').forEach((input) => {
            const group = input.closest('.input-group') || input;
            const wrapper = document.createElement('div');
            wrapper.className = 'mt-2 d-none';
            wrapper.innerHTML =
                '<div class="progress" style="height: 5px;">' +
                    '<div class="progress-bar transition-all" role="progressbar" style="width: 0%;"></div>' +
                '</div>' +
                '<small class="strength-label d-block mt-1 text-muted" style="font-size: 0.75rem;"></small>';
            group.parentNode.insertBefore(wrapper, group.nextSibling);

            const bar = wrapper.querySelector('.progress-bar');
            const label = wrapper.querySelector('.strength-label');

            input.addEventListener('input', () => {
                const val = input.value;
                if (!val) {
                    wrapper.classList.add('d-none');
                    return;
                }
                wrapper.classList.remove('d-none');
                let score = 0;
                if (val.length >= 6) score++;
                if (val.length >= 10) score++;
                if (/[A-Z]/.test(val) && /[a-z]/.test(val)) score++;
                if (/\d/.test(val)) score++;
                if (/[^A-Za-z0-9]/.test(val)) score++;

                if (val.length < 6) {
                    bar.style.width = '25%';
                    bar.className = 'progress-bar bg-danger';
                    label.className = 'strength-label d-block mt-1 text-danger';
                    label.textContent = 'Quá ngắn (tối thiểu 6 ký tự)';
                } else if (score <= 2) {
                    bar.style.width = '50%';
                    bar.className = 'progress-bar bg-warning';
                    label.className = 'strength-label d-block mt-1 text-warning';
                    label.textContent = 'Độ mạnh: Trung bình (nên thêm chữ hoa & số)';
                } else if (score <= 3) {
                    bar.style.width = '75%';
                    bar.className = 'progress-bar bg-info';
                    label.className = 'strength-label d-block mt-1 text-info';
                    label.textContent = 'Độ mạnh: Khá tốt';
                } else {
                    bar.style.width = '100%';
                    bar.className = 'progress-bar bg-success';
                    label.className = 'strength-label d-block mt-1 text-success';
                    label.textContent = 'Độ mạnh: Rất an toàn';
                }
            });
        });

        const confirmInput = document.getElementById('confirmPassword');
        if (confirmInput) {
            const pwdInput = document.getElementById('newPassword') || document.getElementById('password');
            if (pwdInput) {
                const checkMatch = () => {
                    if (confirmInput.value && confirmInput.value !== pwdInput.value) {
                        confirmInput.setCustomValidity('Mật khẩu xác nhận chưa khớp');
                    } else {
                        confirmInput.setCustomValidity('');
                    }
                };
                pwdInput.addEventListener('input', checkMatch);
                confirmInput.addEventListener('input', checkMatch);
            }
        }
    }

    /* 3. Auto Toast from Server Flash Alerts */
    function initServerFlashToasts() {
        const toastTrigger = document.getElementById('apolloServerFlash');
        if (toastTrigger) {
            const msg = toastTrigger.dataset.message;
            const err = toastTrigger.dataset.error;
            if (msg) ApolloUI.toast(msg, 'success');
            if (err) ApolloUI.toast(err, 'danger', 5500);
        }
    }

    /* 4. Custom Confirm Modal & Anti-Double-Submit */
    function initConfirmAndSubmitGuard() {
        const modalEl = document.getElementById('apolloConfirmModal');
        const msgEl = document.getElementById('apolloConfirmMessage');
        const titleEl = document.getElementById('apolloConfirmTitle');
        const okBtn = document.getElementById('apolloConfirmOkBtn');
        let pendingForm = null;
        let clickedSubmitBtn = null;

        document.addEventListener('click', (e) => {
            const btn = e.target.closest('button[type="submit"], input[type="submit"]');
            if (btn) {
                clickedSubmitBtn = btn;
            }
        });

        document.querySelectorAll('form').forEach((form) => {
            form.addEventListener('submit', (e) => {
                const submitter = e.submitter || clickedSubmitBtn || form.querySelector('button[type="submit"]');
                const confirmText = (submitter && submitter.dataset.confirm) || form.dataset.confirm;

                if (confirmText && form.dataset.confirmed !== 'true') {
                    e.preventDefault();
                    if (modalEl && window.bootstrap && bootstrap.Modal) {
                        pendingForm = form;
                        pendingForm._submitter = submitter;
                        const variant = (submitter && submitter.dataset.confirmVariant) || form.dataset.confirmVariant || 'danger';
                        const title = (submitter && submitter.dataset.confirmTitle) || form.dataset.confirmTitle || 'Xác nhận thao tác';
                        titleEl.textContent = title;
                        msgEl.textContent = confirmText;
                        okBtn.className = 'btn btn-' + variant + ' px-4 fw-semibold';
                        bootstrap.Modal.getOrCreateInstance(modalEl).show();
                    } else if (window.confirm(confirmText)) {
                        form.dataset.confirmed = 'true';
                        submitWithSpinner(form, submitter);
                        form.submit();
                    }
                    return;
                }

                if (!form.checkValidity()) {
                    return;
                }

                if ((form.method || '').toUpperCase() === 'POST') {
                    if (form.dataset.submitting === 'true') {
                        e.preventDefault();
                        return;
                    }
                    submitWithSpinner(form, submitter);
                }
            });
        });

        if (okBtn && modalEl) {
            okBtn.addEventListener('click', () => {
                if (!pendingForm) return;
                const form = pendingForm;
                const submitter = pendingForm._submitter;
                pendingForm = null;
                form.dataset.confirmed = 'true';
                bootstrap.Modal.getInstance(modalEl).hide();

                if (submitter && submitter.name) {
                    const hidden = document.createElement('input');
                    hidden.type = 'hidden';
                    hidden.name = submitter.name;
                    hidden.value = submitter.value;
                    form.appendChild(hidden);
                }
                submitWithSpinner(form, submitter);
                form.submit();
            });
        }
    }

    function submitWithSpinner(form, submitter) {
        form.dataset.submitting = 'true';
        if (submitter && submitter.tagName === 'BUTTON' && !submitter.dataset.noSpinner) {
            if (submitter.name && !form.querySelector('input[type="hidden"][name="' + submitter.name + '"]')) {
                const hidden = document.createElement('input');
                hidden.type = 'hidden';
                hidden.name = submitter.name;
                hidden.value = submitter.value;
                form.appendChild(hidden);
            }
            submitter.disabled = true;
            const originalWidth = submitter.offsetWidth;
            if (originalWidth > 90) submitter.style.minWidth = originalWidth + 'px';
            submitter.innerHTML = '<span class="spinner-border spinner-border-sm me-2" role="status" aria-hidden="true"></span>Đang xử lý...';
        }
    }

    /* 5. One-Click Copy to Clipboard */
    function initCopyButtons() {
        document.addEventListener('click', (e) => {
            const btn = e.target.closest('[data-copy]');
            if (!btn) return;
            const text = btn.dataset.copy;
            if (!text) return;

            navigator.clipboard.writeText(text).then(() => {
                const oldHtml = btn.innerHTML;
                btn.innerHTML = '<i class="bi bi-check2 text-success me-1"></i>Đã chép';
                btn.classList.add('border-success', 'text-success');
                ApolloUI.toast('Đã sao chép: ' + text, 'success', 2500);
                setTimeout(() => {
                    btn.innerHTML = oldHtml;
                    btn.classList.remove('border-success', 'text-success');
                }, 2000);
            }).catch(() => {
                ApolloUI.toast('Không thể sao chép tự động, vui lòng bôi đen để chép.', 'warning');
            });
        });
    }

    /* 6. Live Table Search / Filter */
    function initLiveTableSearch() {
        document.querySelectorAll('[data-table-search]').forEach((input) => {
            const targetSelector = input.dataset.tableSearch;
            const table = document.querySelector(targetSelector);
            if (!table) return;
            const tbody = table.querySelector('tbody');
            if (!tbody) return;

            const countBadgeSelector = input.dataset.countTarget;
            const countBadge = countBadgeSelector ? document.querySelector(countBadgeSelector) : null;

            input.addEventListener('input', () => {
                const q = input.value.trim().toLowerCase();
                const rows = Array.from(tbody.querySelectorAll('tr:not(.no-match-row)'));
                let visibleCount = 0;

                rows.forEach((row) => {
                    if (row.querySelector('td[colspan]')) return;
                    const match = !q || row.textContent.toLowerCase().includes(q);
                    row.classList.toggle('d-none', !match);
                    if (match) visibleCount++;
                });

                let emptyRow = tbody.querySelector('.no-match-row');
                const hasRealData = rows.some((r) => !r.querySelector('td[colspan]'));
                if (hasRealData && visibleCount === 0) {
                    if (!emptyRow) {
                        const colCount = table.querySelectorAll('thead th').length || 6;
                        emptyRow = document.createElement('tr');
                        emptyRow.className = 'no-match-row';
                        emptyRow.innerHTML =
                            '<td colspan="' + colCount + '" class="text-center py-4 text-muted">' +
                                '<i class="bi bi-search fs-3 d-block mb-2 opacity-50"></i>' +
                                'Không tìm thấy kết quả nào khớp với từ khóa tìm kiếm.' +
                            '</td>';
                        tbody.appendChild(emptyRow);
                    }
                    emptyRow.classList.remove('d-none');
                } else if (emptyRow) {
                    emptyRow.classList.add('d-none');
                }

                if (countBadge && hasRealData) {
                    countBadge.textContent = visibleCount + ' kết quả';
                }
            });
        });
    }

    document.addEventListener('DOMContentLoaded', () => {
        initPasswordToggles();
        initPasswordStrength();
        initServerFlashToasts();
        initConfirmAndSubmitGuard();
        initCopyButtons();
        initLiveTableSearch();
    });
})();
