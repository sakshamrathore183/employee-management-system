/* ============================================================
   employees.js - employee list, search/filter, add, edit, delete
   Uses: GET/POST/PUT/DELETE /api/employees and GET /api/departments
   ============================================================ */

let employeeModal;
let deleteModal;
let employeeIdToDelete = null;

document.addEventListener('DOMContentLoaded', async () => {
    employeeModal = new bootstrap.Modal(document.getElementById('employeeModal'));
    deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));

    // Search runs 300 ms after the user stops typing
    document.getElementById('searchInput').addEventListener('input', debounce(loadEmployees, 300));
    document.getElementById('departmentFilter').addEventListener('change', loadEmployees);
    document.getElementById('statusFilter').addEventListener('change', loadEmployees);
    document.getElementById('clearFiltersBtn').addEventListener('click', clearFilters);
    document.getElementById('addEmployeeBtn').addEventListener('click', openAddModal);
    document.getElementById('employeeForm').addEventListener('submit', saveEmployee);
    document.getElementById('confirmDeleteBtn').addEventListener('click', deleteEmployee);

    // Edit / delete buttons are created dynamically, so we listen on the table (event delegation)
    document.getElementById('employeeTableBody').addEventListener('click', handleTableClick);

    await initAuth();
    await loadDepartments();
    await loadEmployees();

    // dashboard "Add Employee" button links to employees.html?add=true
    if (isAdmin() && new URLSearchParams(window.location.search).get('add') === 'true') {
        openAddModal();
    }
});

async function loadDepartments() {
    try {
        const departments = await api.get('/departments');
        const options = departments
            .map((d) => `<option value="${d.id}">${escapeHtml(d.name)}</option>`)
            .join('');
        document.getElementById('departmentFilter').insertAdjacentHTML('beforeend', options);
        document.getElementById('departmentId').insertAdjacentHTML('beforeend', options);
    } catch (error) {
        showToast(error.message, 'danger');
    }
}

function buildQuery() {
    const params = new URLSearchParams();
    const keyword = document.getElementById('searchInput').value.trim();
    const departmentId = document.getElementById('departmentFilter').value;
    const status = document.getElementById('statusFilter').value;

    if (keyword) params.append('keyword', keyword);
    if (departmentId) params.append('departmentId', departmentId);
    if (status) params.append('status', status);

    const query = params.toString();
    return query ? `?${query}` : '';
}

async function loadEmployees() {
    const tbody = document.getElementById('employeeTableBody');
    try {
        const employees = await api.get('/employees' + buildQuery());
        document.getElementById('resultCount').textContent =
            `${employees.length} employee${employees.length === 1 ? '' : 's'} found`;

        if (employees.length === 0) {
            tbody.innerHTML = `
                <tr><td colspan="8">
                    <div class="empty-state"><i class="bi bi-search"></i>No employees match your search</div>
                </td></tr>`;
            return;
        }

        tbody.innerHTML = employees.map((e) => `
            <tr>
                <td class="ps-3 text-muted">#${e.id}</td>
                <td>
                    <div class="d-flex align-items-center gap-2">
                        <span class="avatar">${escapeHtml(initials(e.firstName, e.lastName))}</span>
                        <div>
                            <div class="employee-name">${escapeHtml(e.fullName)}</div>
                            <div class="small text-muted">${escapeHtml(e.designation)} &middot; ${escapeHtml(e.email)}</div>
                        </div>
                    </div>
                </td>
                <td class="text-nowrap">${escapeHtml(e.phone)}</td>
                <td>${escapeHtml(e.departmentName)}</td>
                <td class="text-end text-nowrap">${formatCurrency(e.salary)}</td>
                <td class="text-nowrap">${formatDate(e.joiningDate)}</td>
                <td>${statusBadge(e.status)}</td>
                ${isAdmin() ? `<td class="text-end pe-3 text-nowrap">
                    <button class="btn btn-sm btn-outline-primary btn-icon" data-action="edit" data-id="${e.id}"
                            title="Edit" aria-label="Edit ${escapeHtml(e.fullName)}">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger btn-icon" data-action="delete" data-id="${e.id}"
                            data-name="${escapeHtml(e.fullName)}" title="Delete" aria-label="Delete ${escapeHtml(e.fullName)}">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>` : ''}
            </tr>`).join('');
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="8" class="text-danger text-center py-4">${escapeHtml(error.message)}</td></tr>`;
        showToast(error.message, 'danger');
    }
}

function clearFilters() {
    document.getElementById('searchInput').value = '';
    document.getElementById('departmentFilter').value = '';
    document.getElementById('statusFilter').value = '';
    loadEmployees();
}

function handleTableClick(event) {
    const button = event.target.closest('button[data-action]');
    if (!button) {
        return;
    }
    const id = button.dataset.id;
    if (button.dataset.action === 'edit') {
        openEditModal(id);
    } else if (button.dataset.action === 'delete') {
        employeeIdToDelete = id;
        document.getElementById('deleteEmployeeName').textContent = button.dataset.name;
        deleteModal.show();
    }
}

/* ---------- Add / Edit ---------- */

function resetForm() {
    const form = document.getElementById('employeeForm');
    form.reset();
    form.elements.id.value = '';
    clearFieldErrors(form);
    document.getElementById('formError').classList.add('d-none');
    // A joining date in the future is not allowed
    const today = new Date();
    today.setMinutes(today.getMinutes() - today.getTimezoneOffset()); // local date, not UTC
    form.elements.joiningDate.max = today.toISOString().split('T')[0];
}

function openAddModal() {
    resetForm();
    document.getElementById('employeeModalTitle').textContent = 'Add Employee';
    document.getElementById('employeeForm').elements.status.value = 'ACTIVE';
    employeeModal.show();
}

async function openEditModal(id) {
    try {
        const employee = await api.get(`/employees/${id}`);
        resetForm();
        const form = document.getElementById('employeeForm');
        document.getElementById('employeeModalTitle').textContent = `Edit Employee #${employee.id}`;
        form.elements.id.value = employee.id;
        form.elements.firstName.value = employee.firstName;
        form.elements.lastName.value = employee.lastName;
        form.elements.email.value = employee.email;
        form.elements.phone.value = employee.phone;
        form.elements.designation.value = employee.designation;
        form.elements.salary.value = employee.salary;
        form.elements.joiningDate.value = employee.joiningDate;
        form.elements.departmentId.value = employee.departmentId;
        form.elements.status.value = employee.status;
        employeeModal.show();
    } catch (error) {
        showToast(error.message, 'danger');
    }
}

async function saveEmployee(event) {
    event.preventDefault();
    const form = event.target;
    const id = form.elements.id.value;
    const saveButton = document.getElementById('saveEmployeeBtn');
    const spinner = saveButton.querySelector('.spinner-border');
    const formError = document.getElementById('formError');

    const payload = {
        firstName: form.elements.firstName.value.trim(),
        lastName: form.elements.lastName.value.trim(),
        email: form.elements.email.value.trim(),
        phone: form.elements.phone.value.trim(),
        designation: form.elements.designation.value.trim(),
        salary: form.elements.salary.value === '' ? null : Number(form.elements.salary.value),
        joiningDate: form.elements.joiningDate.value || null,
        status: form.elements.status.value,
        departmentId: form.elements.departmentId.value === '' ? null : Number(form.elements.departmentId.value)
    };

    saveButton.disabled = true;
    spinner.classList.remove('d-none');
    formError.classList.add('d-none');
    clearFieldErrors(form);

    try {
        if (id) {
            await api.put(`/employees/${id}`, payload);
            showToast('Employee updated successfully');
        } else {
            await api.post('/employees', payload);
            showToast('Employee added successfully');
        }
        employeeModal.hide();
        await loadEmployees();
    } catch (error) {
        // Validation errors are shown under each field; other errors at the top of the form
        if (error.validationErrors) {
            showFieldErrors(form, error.validationErrors);
        } else {
            formError.textContent = error.message;
            formError.classList.remove('d-none');
        }
    } finally {
        saveButton.disabled = false;
        spinner.classList.add('d-none');
    }
}

/* ---------- Delete ---------- */

async function deleteEmployee() {
    if (!employeeIdToDelete) {
        return;
    }
    try {
        await api.delete(`/employees/${employeeIdToDelete}`);
        showToast('Employee deleted');
        await loadEmployees();
    } catch (error) {
        showToast(error.message, 'danger');
    } finally {
        employeeIdToDelete = null;
        deleteModal.hide();
    }
}
