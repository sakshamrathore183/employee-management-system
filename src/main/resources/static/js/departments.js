/* ============================================================
   departments.js - department list, add, edit, delete
   Uses: GET/POST/PUT/DELETE /api/departments
   ============================================================ */

let departmentModal;
let deleteModal;
let departmentIdToDelete = null;

document.addEventListener('DOMContentLoaded', async () => {
    departmentModal = new bootstrap.Modal(document.getElementById('departmentModal'));
    deleteModal = new bootstrap.Modal(document.getElementById('deleteModal'));

    document.getElementById('addDepartmentBtn').addEventListener('click', openAddModal);
    document.getElementById('departmentForm').addEventListener('submit', saveDepartment);
    document.getElementById('confirmDeleteBtn').addEventListener('click', deleteDepartment);
    document.getElementById('departmentTableBody').addEventListener('click', handleTableClick);

    await initAuth();
    loadDepartments();
});

async function loadDepartments() {
    const tbody = document.getElementById('departmentTableBody');
    try {
        const departments = await api.get('/departments');

        if (departments.length === 0) {
            tbody.innerHTML = `
                <tr><td colspan="5">
                    <div class="empty-state"><i class="bi bi-diagram-3"></i>No departments yet. Add your first one.</div>
                </td></tr>`;
            return;
        }

        tbody.innerHTML = departments.map((d) => `
            <tr>
                <td class="ps-3 text-muted">#${d.id}</td>
                <td class="fw-semibold">${escapeHtml(d.name)}</td>
                <td class="text-muted">${escapeHtml(d.description) || '<span class="fst-italic">No description</span>'}</td>
                <td class="text-center">
                    <a href="employees.html" class="badge rounded-pill text-bg-light text-decoration-none border"
                       title="View employees">${d.employeeCount}</a>
                </td>
                ${isAdmin() ? `<td class="text-end pe-3 text-nowrap">
                    <button class="btn btn-sm btn-outline-primary btn-icon" data-action="edit" data-id="${d.id}"
                            title="Edit" aria-label="Edit ${escapeHtml(d.name)}">
                        <i class="bi bi-pencil"></i>
                    </button>
                    <button class="btn btn-sm btn-outline-danger btn-icon" data-action="delete" data-id="${d.id}"
                            data-name="${escapeHtml(d.name)}" title="Delete" aria-label="Delete ${escapeHtml(d.name)}">
                        <i class="bi bi-trash"></i>
                    </button>
                </td>` : ''}
            </tr>`).join('');
    } catch (error) {
        tbody.innerHTML = `<tr><td colspan="5" class="text-danger text-center py-4">${escapeHtml(error.message)}</td></tr>`;
        showToast(error.message, 'danger');
    }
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
        departmentIdToDelete = id;
        document.getElementById('deleteDepartmentName').textContent = button.dataset.name;
        deleteModal.show();
    }
}

function resetForm() {
    const form = document.getElementById('departmentForm');
    form.reset();
    form.elements.id.value = '';
    clearFieldErrors(form);
    document.getElementById('formError').classList.add('d-none');
}

function openAddModal() {
    resetForm();
    document.getElementById('departmentModalTitle').textContent = 'Add Department';
    departmentModal.show();
}

async function openEditModal(id) {
    try {
        const department = await api.get(`/departments/${id}`);
        resetForm();
        const form = document.getElementById('departmentForm');
        document.getElementById('departmentModalTitle').textContent = 'Edit Department';
        form.elements.id.value = department.id;
        form.elements.name.value = department.name;
        form.elements.description.value = department.description || '';
        departmentModal.show();
    } catch (error) {
        showToast(error.message, 'danger');
    }
}

async function saveDepartment(event) {
    event.preventDefault();
    const form = event.target;
    const id = form.elements.id.value;
    const formError = document.getElementById('formError');
    const saveButton = document.getElementById('saveDepartmentBtn');

    const payload = {
        name: form.elements.name.value.trim(),
        description: form.elements.description.value.trim() || null
    };

    saveButton.disabled = true;
    formError.classList.add('d-none');
    clearFieldErrors(form);

    try {
        if (id) {
            await api.put(`/departments/${id}`, payload);
            showToast('Department updated successfully');
        } else {
            await api.post('/departments', payload);
            showToast('Department added successfully');
        }
        departmentModal.hide();
        await loadDepartments();
    } catch (error) {
        if (error.validationErrors) {
            showFieldErrors(form, error.validationErrors);
        } else {
            formError.textContent = error.message;
            formError.classList.remove('d-none');
        }
    } finally {
        saveButton.disabled = false;
    }
}

async function deleteDepartment() {
    if (!departmentIdToDelete) {
        return;
    }
    try {
        await api.delete(`/departments/${departmentIdToDelete}`);
        showToast('Department deleted');
        await loadDepartments();
    } catch (error) {
        // e.g. 409: department still has employees
        showToast(error.message, 'danger');
    } finally {
        departmentIdToDelete = null;
        deleteModal.hide();
    }
}
