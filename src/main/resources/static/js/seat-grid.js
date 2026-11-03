(function () {
    'use strict';

    var grid = document.getElementById('seat-grid');
    if (!grid) {
        return;
    }
    var form = document.getElementById('reserve-form');
    var pickbar = document.getElementById('pickbar');
    var hiddenSeat = document.getElementById('f-seat-id');
    var hiddenSlots = document.getElementById('f-slots');
    var summarySeat = document.getElementById('pick-seat');
    var summaryTime = document.getElementById('pick-time');
    var toast = document.getElementById('grid-toast');
    var dateLabel = grid.getAttribute('data-date-label') || '';
    var maxSlots = parseInt(grid.getAttribute('data-max-slots') || '4', 10);
    var toastTimer = null;

    var seatId = null;
    var seatNo = '';
    var anchor = null;
    var selected = [];

    function slotLabel(slot) {
        return (slot < 10 ? '0' : '') + slot + ':00';
    }

    function showToast(message) {
        if (!toast) {
            return;
        }
        toast.textContent = message;
        toast.classList.add('show');
        clearTimeout(toastTimer);
        toastTimer = setTimeout(function () {
            toast.classList.remove('show');
        }, 3200);
    }

    function resetSelection() {
        seatId = null;
        seatNo = '';
        anchor = null;
        selected = [];
        render();
    }

    function render() {
        var cells = grid.querySelectorAll('.seat-cell');
        for (var i = 0; i < cells.length; i++) {
            cells[i].classList.remove('cell-selected');
            cells[i].classList.remove('is-tail');
        }
        if (!seatId || selected.length === 0) {
            pickbar.classList.remove('show');
            hiddenSeat.value = '';
            hiddenSlots.value = '';
            return;
        }
        var max = Math.max.apply(null, selected);
        var min = Math.min.apply(null, selected);
        for (var j = 0; j < cells.length; j++) {
            var cell = cells[j];
            if (cell.getAttribute('data-seat') === String(seatId)) {
                var slot = parseInt(cell.getAttribute('data-slot'), 10);
                if (selected.indexOf(slot) >= 0) {
                    cell.classList.add('cell-selected');
                    if (slot === max) {
                        cell.classList.add('is-tail');
                    }
                }
            }
        }
        hiddenSeat.value = seatId;
        hiddenSlots.value = selected.slice().sort(function (a, b) { return a - b; }).join(',');
        summarySeat.textContent = seatNo;
        summaryTime.textContent = dateLabel + ' · ' + slotLabel(min) + ' - ' + slotLabel(max + 1) + ' · ' + selected.length + ' 个时段';
        pickbar.classList.add('show');
    }

    function pick(cell) {
        var slot = parseInt(cell.getAttribute('data-slot'), 10);
        var sid = cell.getAttribute('data-seat');
        var sno = cell.getAttribute('data-seat-no');

        if (seatId !== null && String(seatId) === sid) {
            if (selected.length === 1 && selected[0] === slot) {
                resetSelection();
                return;
            }
            var min = Math.min(anchor, slot);
            var max = Math.max(anchor, slot);
            if (max - min + 1 > maxSlots) {
                showToast('单次最多选择 ' + maxSlots + ' 个连续时段，已重新以当前时段为起点');
                anchor = slot;
                selected = [slot];
            } else {
                selected = [];
                for (var i = min; i <= max; i++) {
                    selected.push(i);
                }
            }
        } else {
            seatId = sid;
            seatNo = sno;
            anchor = slot;
            selected = [slot];
        }
        render();
    }

    var cells = grid.querySelectorAll('.seat-cell');
    for (var i = 0; i < cells.length; i++) {
        (function (cell) {
            cell.addEventListener('click', function () {
                if (!cell.classList.contains('cell-free')) {
                    var status = cell.getAttribute('data-status');
                    if (status === 'TAKEN') {
                        showToast('该时段已被其他同学预约');
                    } else if (status === 'MINE') {
                        showToast('这是你自己的预约');
                    } else if (status === 'PAST') {
                        showToast('该时段已过，无法预约');
                    }
                    return;
                }
                pick(cell);
            });
        })(cells[i]);
    }

    var clearBtn = document.getElementById('pick-clear');
    if (clearBtn) {
        clearBtn.addEventListener('click', resetSelection);
    }

    if (form) {
        form.addEventListener('submit', function (event) {
            if (!hiddenSeat.value || !hiddenSlots.value) {
                event.preventDefault();
                showToast('请先在座位表中点击选择时段');
                return;
            }
            var submitBtn = form.querySelector('button[type="submit"]');
            if (submitBtn) {
                submitBtn.disabled = true;
                submitBtn.textContent = '提交中…';
            }
        });
    }
})();
