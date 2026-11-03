(function () {
    'use strict';

    // 自动淡出提示
    document.querySelectorAll('.flash').forEach(function (el) {
        var timer = setTimeout(function () {
            el.style.transition = 'opacity .3s ease, transform .3s ease';
            el.style.opacity = '0';
            el.style.transform = 'translateY(-6px)';
            setTimeout(function () { el.remove(); }, 320);
        }, 5200);
        var close = el.querySelector('.flash-close');
        if (close) {
            close.addEventListener('click', function () {
                clearTimeout(timer);
                el.remove();
            });
        }
    });

    // 危险操作二次确认
    document.querySelectorAll('form[data-confirm]').forEach(function (form) {
        form.addEventListener('submit', function (event) {
            if (!window.confirm(form.getAttribute('data-confirm'))) {
                event.preventDefault();
            }
        });
    });

    // 复制签到码
    document.querySelectorAll('[data-copy]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var text = btn.getAttribute('data-copy');
            copyText(text).then(function () {
                var original = btn.innerHTML;
                btn.innerHTML = '已复制';
                btn.disabled = true;
                setTimeout(function () {
                    btn.innerHTML = original;
                    btn.disabled = false;
                }, 1200);
            }).catch(function () {
                window.prompt('请手动复制签到码', text);
            });
        });
    });

    function copyText(text) {
        if (navigator.clipboard && window.isSecureContext) {
            return navigator.clipboard.writeText(text);
        }
        return new Promise(function (resolve, reject) {
            var textarea = document.createElement('textarea');
            textarea.value = text;
            textarea.style.position = 'fixed';
            textarea.style.opacity = '0';
            document.body.appendChild(textarea);
            textarea.select();
            try {
                document.execCommand('copy');
                resolve();
            } catch (e) {
                reject(e);
            } finally {
                document.body.removeChild(textarea);
            }
        });
    }

    // 下拉筛选自动提交
    document.querySelectorAll('select.auto-submit').forEach(function (select) {
        select.addEventListener('change', function () {
            if (select.form) {
                select.form.submit();
            }
        });
    });

    // 管理端侧边栏（移动端）
    var sidebarToggle = document.querySelector('.sidebar-toggle');
    if (sidebarToggle) {
        sidebarToggle.addEventListener('click', function () {
            document.body.classList.toggle('sidebar-open');
        });
    }
    var overlay = document.querySelector('.sidebar-overlay');
    if (overlay) {
        overlay.addEventListener('click', function () {
            document.body.classList.remove('sidebar-open');
        });
    }

    // 登录页演示账号一键填充
    document.querySelectorAll('[data-demo-user]').forEach(function (btn) {
        btn.addEventListener('click', function () {
            var noInput = document.getElementById('studentNo');
            var pwdInput = document.getElementById('password');
            if (noInput && pwdInput) {
                noInput.value = btn.getAttribute('data-demo-user');
                pwdInput.value = btn.getAttribute('data-demo-pass');
                pwdInput.focus();
            }
        });
    });

    // 日期输入限制在可选范围
    document.querySelectorAll('input[type="date"][data-min]').forEach(function (input) {
        input.min = input.getAttribute('data-min');
        input.max = input.getAttribute('data-max');
    });

    // 提交后禁用按钮，避免重复提交（仅对带 data-submit-once 的表单）
    document.querySelectorAll('form[data-submit-once]').forEach(function (form) {
        form.addEventListener('submit', function () {
            var btn = form.querySelector('button[type="submit"]');
            if (btn) {
                setTimeout(function () {
                    btn.disabled = true;
                    btn.classList.add('disabled');
                }, 10);
            }
        });
    });
})();
