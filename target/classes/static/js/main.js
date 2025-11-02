function editActivity(id, name, description) {
    document.getElementById('editActivityName').value = name;
    document.getElementById('editActivityDescription').value = description || '';
    document.getElementById('editActivityForm').action = '/activities/' + id + '/update';

    const modal = new bootstrap.Modal(document.getElementById('editActivityModal'));
    modal.show();
}

function addSubActivity(activityId) {
    document.getElementById('subActivityName').value = '';
    document.getElementById('subActivityDescription').value = '';
    document.getElementById('addSubActivityForm').action = '/activities/' + activityId + '/sub-activities';

    const modal = new bootstrap.Modal(document.getElementById('addSubActivityModal'));
    modal.show();
}

function editSubActivity(id, name, description) {
    document.getElementById('editSubActivityName').value = name;
    document.getElementById('editSubActivityDescription').value = description || '';
    document.getElementById('editSubActivityForm').action = '/sub-activities/' + id + '/update';

    const modal = new bootstrap.Modal(document.getElementById('editSubActivityModal'));
    modal.show();
}

document.addEventListener('DOMContentLoaded', function() {
    const addActivityModal = document.getElementById('addActivityModal');
    addActivityModal.addEventListener('hidden.bs.modal', function () {
        document.getElementById('activityName').value = '';
        document.getElementById('activityDescription').value = '';
    });

    const editActivityModal = document.getElementById('editActivityModal');
    editActivityModal.addEventListener('hidden.bs.modal', function () {
        document.getElementById('editActivityName').value = '';
        document.getElementById('editActivityDescription').value = '';
    });

    const addSubActivityModal = document.getElementById('addSubActivityModal');
    addSubActivityModal.addEventListener('hidden.bs.modal', function () {
        document.getElementById('subActivityName').value = '';
        document.getElementById('subActivityDescription').value = '';
    });

    const editSubActivityModal = document.getElementById('editSubActivityModal');
    editSubActivityModal.addEventListener('hidden.bs.modal', function () {
        document.getElementById('editSubActivityName').value = '';
        document.getElementById('editSubActivityDescription').value = '';
    });
});