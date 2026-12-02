/* 读者借阅记录 */
let records = [];

function render(records) {
    const body = document.getElementById('record-body');
    const empty = document.getElementById('record-empty');
    document.getElementById('record-tip').textContent = '共 ' + records.length + ' 条';

    const borrowing = records.filter(function (r) { return r.status === 'BORROWED'; }).length;
    const returned = records.filter(function (r) { return r.status === 'RETURNED'; }).length;
    const overdue = records.filter(function (r) {
        return r.status === 'BORROWED' && r.dueDate && r.dueDate < todayStr();
    }).length;

    document.getElementById('stat-borrowing').textContent = borrowing;
    document.getElementById('stat-returned').textContent = returned;
    document.getElementById('stat-overdue').textContent = overdue;
    document.getElementById('stat-total').textContent = records.length;

    if (!records.length) {
        body.innerHTML = '';
        empty.style.display = 'block';
        return;
    }
    empty.style.display = 'none';
    body.innerHTML = records.map(function (r) {
        const canReturn = r.status === 'BORROWED';
        const canRenew = canReturn && !(r.overdueDays > 0) && (r.renewCount || 0) < 2;
        return '' +
            '<tr>' +
            '  <td class="mono">#' + r.id + '</td>' +
            '  <td><div class="strong">' + esc(r.bookTitle || '—') + '</div><div class="sub">图书编号 ' + r.bookId + '</div></td>' +
            '  <td class="nowrap">' + fmtDate(r.borrowDate) + '</td>' +
            '  <td class="nowrap">' + fmtDate(r.dueDate) +
            '    <div class="sub">已续借 ' + (r.renewCount || 0) + ' 次</div></td>' +
            '  <td class="nowrap">' + fmtDate(r.returnDate) + '</td>' +
            '  <td>' + borrowStatusTag(r) + '</td>' +
            '  <td class="right nowrap">' + (canReturn
            ? (canRenew ? '<button type="button" class="btn-link js-renew" data-id="' + r.id + '">续借</button>' : '') +
              '<button type="button" class="btn btn-ghost btn-sm js-return" data-id="' + r.id + '">归还</button>'
            : '<span class="mono">已完成</span>') + '</td>' +
            '</tr>';
    }).join('');
}

async function loadRecords() {
    try {
        records = await http.get('/borrows/my');
        render(records);
    } catch (e) {
        toast(e.message, 'error');
    }
}

document.getElementById('record-body').addEventListener('click', async function (event) {
    const returnBtn = event.target.closest('.js-return');
    const renewBtn = event.target.closest('.js-renew');

    if (returnBtn) {
        if (!window.confirm('确认归还这本图书吗？')) {
            return;
        }
        try {
            const record = await http.put('/borrows/' + returnBtn.dataset.id + '/return');
            toast(record.overdueDays > 0
                ? '归还成功，逾期 ' + record.overdueDays + ' 天，罚金 ¥' + Number(record.fine).toFixed(2)
                : '归还成功', 'success');
            await loadRecords();
        } catch (e) {
            toast(e.message, 'error');
        }
        return;
    }

    if (renewBtn) {
        if (!window.confirm('确认续借该图书 30 天吗？最多可续借 2 次。')) {
            return;
        }
        try {
            await http.put('/borrows/' + renewBtn.dataset.id + '/renew');
            toast('续借成功，应还日期已延长 30 天', 'success');
            await loadRecords();
        } catch (e) {
            toast(e.message, 'error');
        }
    }
});

loadRecords();
