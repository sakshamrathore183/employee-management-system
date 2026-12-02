/* ============================================================
   dashboard.js - loads statistics from GET /api/dashboard
   and recent employees from GET /api/employees
   ============================================================ */

document.addEventListener('DOMContentLoaded', async () => {
    await initAuth();
    loadStats();
    loadRecentEmployees();
});

async function loadStats() {
    const barsContainer = document.getElementById('departmentBars');
    try {
        const stats = await api.get('/dashboard');

        document.getElementById('totalEmployees').textContent = stats.totalEmployees;
        document.getElementById('activeEmployees').textContent = stats.activeEmployees;
        document.getElementById('inactiveEmployees').textContent = stats.inactiveEmployees;
        document.getElementById('totalDepartments').textContent = stats.totalDepartments;

        if (stats.employeesPerDepartment.length === 0) {
            barsContainer.innerHTML = `
                <div class="empty-state"><i class="bi bi-diagram-3"></i>No departments yet</div>`;
            return;
        }

        const max = Math.max(...stats.employeesPerDepartment.map((d) => d.employeeCount), 1);
        barsContainer.innerHTML = stats.employeesPerDepartment.map((dept) => {
            const percent = Math.round((dept.employeeCount / max) * 100);
            return `
                <div class="dept-bar-row">
                    <div class="d-flex justify-content-between small mb-1">
                        <span class="fw-semibold">${escapeHtml(dept.departmentName)}</span>
                        <span class="text-muted">${dept.employeeCount}</span>
                    </div>
                    <div class="progress" role="progressbar" aria-valuenow="${dept.employeeCount}"
                         aria-valuemin="0" aria-valuemax="${max}">
                        <div class="progress-bar" style="width: ${percent}%"></div>
                    </div>
                </div>`;
        }).join('');
    } catch (error) {
        barsContainer.innerHTML = `<div class="alert alert-danger mb-0">${escapeHtml(error.message)}</div>`;
        showToast(error.message, 'danger');
    }
}

async function loadRecentEmployees() {
    const tbody = document.getElementById('recentEmployees');
    try {
        const employees = await api.get('/employees');
        const recent = employees
            .slice()
            .sort((a, b) => b.joiningDate.localeCompare(a.joiningDate))
            .slice(0, 5);

        if (recent.length === 0) {
            tbody.innerHTML = `<tr><td colspan="4" class="empty-state">No employees yet</td></tr>`;
            return;
        }

        tbody.innerHTML = recent.map((e) => `
            <tr>
                <td>
                    <div class="d-flex align-items-center gap-2">
                        <span class="avatar">${escapeHtml(initials(e.firstName, e.lastName))}</span>
                        <div>
                            <div class="employee-name">${escapeHtml(e.fullName)}</div>
                            <div class="small text-muted">${escapeHtml(e.designation)}</div>
                        </div>
                    </div>
                </td>
                <td>${escapeHtml(e.departmentName)}</td>
                <td class="text-nowrap">${formatDate(e.joiningDate)}</td>
                <td>${statusBadge(e.status)}</td>
            </tr>`).join('');
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="4" class="text-danger text-center">${escapeHtml(error.message)}</td></tr>`;
    }
}
