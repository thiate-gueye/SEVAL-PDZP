(() => {
    const ENDPOINTS = {
        utilisateurs: '/utilisateurs',
        catalogue: '/permissions/catalogue',
        permissions: id => `/${id}/permissions`,
        activation: '/changestatus'
    };

    const groups = [
        {
            name: 'Référentiels',
            items: [
                {
                    id: 'composantes',
                    name: 'Composantes / Sous-composantes',
                    permissions: [
                        'COMPOSANTES_CONSULTER',
                        'COMPOSANTES_AJOUTER',
                        'COMPOSANTES_MODIFIER',
                        'COMPOSANTES_SUPPRIMER'
                    ]
                },
                {
                    id: 'secteurs',
                    name: 'Secteurs',
                    permissions: [
                        'SECTEURS_CONSULTER',
                        'SECTEURS_AJOUTER',
                        'SECTEURS_MODIFIER',
                        'SECTEURS_SUPPRIMER'
                    ]
                },
                {
                    id: 'indicateurs',
                    name: 'Indicateurs',
                    permissions: [
                        'INDICATEURS_CONSULTER',
                        'INDICATEURS_AJOUTER',
                        'INDICATEURS_MODIFIER',
                        'INDICATEURS_SUIVRE',
                        'INDICATEURS_SUPPRIMER'
                    ]
                },
                {
                    id: 'prestataires',
                    name: 'Prestataires',
                    permissions: [
                        'PRESTATAIRES_CONSULTER',
                        'PRESTATAIRES_AJOUTER',
                        'PRESTATAIRES_MODIFIER',
                        'PRESTATAIRES_SUPPRIMER'
                    ]
                }
            ]
        },
        {
            name: 'Gestion stratégique',
            items: [
                {
                    id: 'strategies',
                    name: 'Stratégies',
                    permissions: [
                        'STRATEGIES_CONSULTER',
                        'STRATEGIES_AJOUTER',
                        'STRATEGIES_MODIFIER',
                        'STRATEGIES_SUPPRIMER'
                    ]
                },
                {
                    id: 'ptba',
                    name: 'PTBA',
                    permissions: [
                        'PTBA_CONSULTER',
                        'PTBA_AJOUTER',
                        'PTBA_MODIFIER',
                        'PTBA_SUIVRE',
                        'PTBA_SUPPRIMER',
                        'PTBA_APPROUVER'
                    ]
                },
                {
                    id: 'marches',
                    name: 'Marchés',
                    permissions: [
                        'MARCHES_CONSULTER',
                        'MARCHES_MODIFIER'
                    ]
                }
            ]
        },
        {
            name: 'Gestion opérationnelle',
            items: [
                {
                    id: 'atl_form',
                    name: 'Planning des ateliers et formations',
                    permissions: [
                        'ATL_FORM_CONSULTER',
                        'ATL_FORM_AJOUTER',
                        'ATL_FORM_MODIFIER',
                        'ATL_FORM_SUIVRE',
                        'ATL_FORM_SUPPRIMER'
                    ]
                },
                {
                    id: 'travaux',
                    name: 'Planning des marchés de travaux',
                    permissions: [
                        'TRAVAUX_CONSULTER',
                        'TRAVAUX_AJOUTER',
                        'TRAVAUX_MODIFIER',
                        'TRAVAUX_SUIVRE',
                        'TRAVAUX_SUPPRIMER'
                    ]
                },
                {
                    id: 'fournitures',
                    name: 'Planning des marchés de fournitures',
                    permissions: [
                        'FOURNITURES_CONSULTER',
                        'FOURNITURES_AJOUTER',
                        'FOURNITURES_MODIFIER',
                        'FOURNITURES_SUIVRE',
                        'FOURNITURES_SUPPRIMER'
                    ]
                },
                {
                    id: 'consultances',
                    name: 'Planning des marchés de consultances',
                    permissions: [
                        'CONSULTANCES_CONSULTER',
                        'CONSULTANCES_AJOUTER',
                        'CONSULTANCES_MODIFIER',
                        'CONSULTANCES_SUIVRE',
                        'CONSULTANCES_SUPPRIMER'
                    ]
                },
                {
                    id: 'sectoriel',
                    name: 'Planning sectoriel',
                    permissions: [
                        'SECTORIEL_CONSULTER',
                        'SECTORIEL_AJOUTER',
                        'SECTORIEL_MODIFIER',
                        'SECTORIEL_SUPPRIMER'
                    ]
                }
            ]
        },
        {
            name: 'Gestion financière',
            items: [
                {
                    id: 'decaissements',
                    name: 'Gestion des décaissements',
                    permissions: [
                        'DECAISSEMENTS_CONSULTER',
                        'DECAISSEMENTS_AJOUTER',
                        'DECAISSEMENTS_MODIFIER',
                        'DECAISSEMENTS_SUPPRIMER'
                    ]
                }
            ]
        },
        {
            name: 'Administration',
            items: [
                {
                    id: 'utilisateurs',
                    name: 'Gestion des utilisateurs',
                    permissions: [
                        'UTILISATEURS_CONSULTER',
                        'UTILISATEURS_AJOUTER',
                        'UTILISATEURS_MODIFIER',
                        'UTILISATEURS_SUIVRE',
                        'UTILISATEURS_SUPPRIMER'
                    ]
                }
            ]
        }
    ];

    const modules = groups.flatMap(group => group.items);
    const permissionColumns = [
        { suffix: '_CONSULTER', label: 'Consulter' },
        { suffix: '_AJOUTER', label: 'Ajouter' },
        { suffix: '_MODIFIER', label: 'Modifier' },
        { suffix: '_SUIVRE', label: 'Suivre' },
        { suffix: '_SUPPRIMER', label: 'Supprimer' },
        { suffix: '_APPROUVER', label: 'Approuver' }
    ];

    const emptyPerm = () =>
        Object.fromEntries(
            modules.map(module => [module.id, []])
        );

    const permissionModule = new Map(
        modules.flatMap(module =>
            module.permissions.map(permission => [
                permission,
                module.id
            ])
        )
    );

    let users = [];
    let cataloguePermissions = [];
    const selectedId = document.body.getAttribute("data-selected-id");
    let selected = null;
     if (selectedId)
        selected = selectedId
    let draft = emptyPerm();
    let original = emptyPerm();
    let editing = null;
    let loadingUsers = false;
    let loadingPermissions = false;
    let savingPermissions = false;


    const byID = id => document.getElementById(id);
    const clone = value => JSON.parse(JSON.stringify(value));
    const esc = value =>
        String(value ?? '').replace(/[&<>"']/g, char => ({
            '&': '&amp;', '<': '&lt;', '>': '&gt;', '"': '&quot;', "'": '&#39;'
        })[char]);

    function fullName(user) {
        if (user.fullName) return user.fullName;
        return [user.firstName, user.lastName].filter(Boolean).join(' ');
    }

    function initials(user) {
        const name = fullName(user).trim();
        return name.split(/\s+/).filter(Boolean).slice(0, 2).map(part => part[0]).join('').toUpperCase() || '?';
    }

    function displayRole(user) {
        if (user.admin) return 'Administrateur';
        return (user.role || '').replace('_', ' ') || 'Non défini';
    }

    function displayFunction(user) {
        return (user.role || '').replace('_', ' ') || 'Non renseignée';
    }

    function isActive(user) {
        return user.actif !== undefined
            ? Boolean(user.actif)
            : Boolean(user.active);
    }

    function isLocked(user) {
        // Conservation de la règle de la maquette initiale.
        return Number(user.id) === 1;
    }

    function chosen() {
        return users.find(
            user => Number(user.id) === Number(selected)
        );
    }

    function countPermissions(permissionObject) {
        return Object.values(permissionObject || {})
            .reduce(
                (total, permissions) =>
                    total + (permissions || []).length,
                0
            );
    }

    function flattenPermissions(permissionObject) {
        return [
            ...new Set(
                Object.values(permissionObject || {}).flat()
            )
        ];
    }

    function setBusy(elementId, busy) {
        const element = byID(elementId);
        if (element) element.disabled = busy;
    }

    function csrfHeaders() {
        const headers = {};
        const headerMeta = document.querySelector('meta[name="_csrf_header"]');
        const tokenMeta = document.querySelector('meta[name="_csrf"]');
        if (headerMeta && tokenMeta) {
            headers[headerMeta.content] = tokenMeta.content;
        }
        return headers;
    }

    function apiRequest(url, options = {}) {
        return $.ajax({
            url: url,
            type: options.method || 'GET',
            headers: {
                ...csrfHeaders(),
                ...(options.headers || {})
            },
            contentType: 'application/json; charset=UTF-8',
            dataType: 'text',
            data: options.body !== undefined
                ? options.body
                : undefined,
            cache: false
        }).then(
            function (response, textStatus, xhr) {
                // Gestion des réponses sans contenu.
                if (
                    xhr.status === 204 ||
                    response == null ||
                    response === ''
                ) {
                    return null;
                }

                // Certaines routes renvoient du JSON,
                // d'autres peuvent renvoyer du texte.
                try {
                    return JSON.parse(response);
                } catch (_) {
                    return response;
                }
            },
            function (xhr) {
                let message = '';

                if (xhr.responseJSON) {
                    message = xhr.responseJSON.message ||
                              xhr.responseJSON.error ||
                              '';
                }

                if (!message && xhr.responseText) {
                    message = xhr.responseText;
                }

                throw new Error(
                    message || `Erreur HTTP ${xhr.status}`
                );
            }
        );
    }

    function normalizeUser(user) {
        return {
            ...user,
            id: Number(user.id),
            fullName: fullName(user),
            email: user.email || user.username || '',
            func: displayFunction(user),
            role: displayRole(user),
            active: isActive(user),
            lastLogin: user.lastLogin || null
        };
    }

    async function chargerUtilisateurs() {
        loadingUsers = true;

        try {
            const data = await apiRequest(
                ENDPOINTS.utilisateurs
            );

            users = (Array.isArray(data) ? data : [])
                .map(normalizeUser);

            renderList();

            if (!users.length) {
                selected = null;
                afficherDetailVide();
                return;
            }

            const currentUserExists = users.some(
                user => Number(user.id) === Number(selected)
            );

            if (!currentUserExists) {
                selected = users[0].id;
            }

            await selectUser(selected);

        } finally {
            loadingUsers = false;
        }
    }

    async function chargerCataloguePermissions() {
        const data = await apiRequest(
            ENDPOINTS.catalogue
        );

        cataloguePermissions = Array.isArray(data)
            ? data
            : [];

        const disponibles = new Set(cataloguePermissions);

        const inconnues = modules.flatMap(module =>
            module.permissions.filter(
                permission => !disponibles.has(permission)
            )
        );

        if (inconnues.length) {
            console.warn(
                'Codes de permissions absents du catalogue Java :',
                inconnues
            );
        }
    }

    async function chargerPermissionsUtilisateur(userId) {
        loadingPermissions = true;

        try {
            const data = await apiRequest(
                ENDPOINTS.permissions(userId)
            );

            const permissions = Array.isArray(data)
                ? data
                : [];

            const disponibles = new Set(cataloguePermissions);

            draft = emptyPerm();

            permissions.forEach(permission => {
                const moduleId = permissionModule.get(permission);

                if (
                    moduleId &&
                    disponibles.has(permission)
                ) {
                    draft[moduleId].push(permission);
                }
            });

            original = clone(draft);

        } finally {
            loadingPermissions = false;
        }
    }

    function renderList() {
            const searchElement = byID('userSearch');
            const statusElement = byID('statusFilter');

            const query = (searchElement?.value || '')
                .trim()
                .toLocaleLowerCase('fr');

            const status = statusElement?.value || 'all';

            const filteredUsers = users.filter(user => {
                const searchable = [
                    fullName(user),
                    user.email,
                    user.func,
                    user.role
                ].join(' ').toLocaleLowerCase('fr');

                const matchesSearch = searchable.includes(query);
                const active = isActive(user);

                const matchesStatus =
                    status === 'all' ||
                    (status === 'active' && active) ||
                    (status === 'inactive' && !active);

                return matchesSearch && matchesStatus;
            });

            const listElement = byID('userList');
            if (!listElement) return;

            listElement.innerHTML = filteredUsers.length
                ? filteredUsers.map(user => {
                    const active = isActive(user);
                    const id = Number(user.id);

                    return `
                        <div
                            class="user ${id === Number(selected) ? 'selected' : ''}"
                            data-id="${id}"
                            tabindex="0"
                            role="button"
                            aria-pressed="${id === Number(selected)}"
                        >
                            <div class="user-avatar">
                                ${esc(initials(user))}
                            </div>

                            <div class="user-meta">
                                <div class="user-name">
                                    ${esc(fullName(user))}
                                </div>

                                <div class="email">
                                    ${esc(user.email)}
                                </div>

                                <div class="badges">
                                    <span class="status ${active ? 'active' : 'inactive'}">
                                        ${active ? '● Actif' : '● Inactif'}
                                    </span>

                                    <span class="role">
                                        ${esc(displayRole(user))}
                                    </span>
                                </div>
                            </div>
                        </div>
                    `;
                }).join('')
                : `
                    <div class="empty">
                        <i
                            class="fas fa-light fa-user-xmark"
                            style="font-size:24px;display:block;margin-bottom:8px"
                        ></i>
                        Aucun utilisateur trouvé.
                    </div>
                `;

            if (byID('userCount')) {
                byID('userCount').textContent =
                    `${filteredUsers.length} compte(s)`;
            }
        }


    function renderDetail() {
            const user = chosen();

            if (!user) {
                afficherDetailVide();
                return;
            }

            const locked = isLocked(user);

            if (byID('detailAvatar')) {
                byID('detailAvatar').textContent = initials(user);
            }

            if (byID('detailName')) {
                byID('detailName').textContent = fullName(user);
            }

            if (byID('detailEmail')) {
                byID('detailEmail').textContent = user.email || '';
            }

            if (byID('detailBadges')) {
                byID('detailBadges').innerHTML = `
                    <span class="status ${isActive(user) ? 'active' : 'inactive'}">
                        ${isActive(user) ? '● Actif' : '● Inactif'}
                    </span>

                    <span class="role">
                        ${esc(displayRole(user))}
                    </span>
                `;
            }

            if (byID('infoFunction')) {
                byID('infoFunction').textContent =
                    displayFunction(user);
            }

            if (byID('infoLogin')) {
                if (user.lastLogin == null) {
                    byID('infoLogin').textContent = 'Jamais connecté';
                } else {
                    const log = new Date(user.lastLogin);
                    byID('infoLogin').textContent = log.toLocaleString();
                }
            }

            if (byID('toggleUser')) {
                byID('toggleUser').innerHTML = isActive(user)
                    ? '<i class="fas fa-light fa-user-lock"></i> Désactiver'
                    : '<i class="fas fa-light fa-user-check"></i> Activer';

                byID('toggleUser').disabled = locked;
            }

            const permissionBody = byID('permBody');

            if (permissionBody) {
                permissionBody.innerHTML = groups.map(group => `
                    <tr class="group-row">
                        <td colspan="${permissionColumns.length + 1}">
                            ${esc(group.name)}
                        </td>
                    </tr>

                    ${group.items.map(module => `
                        <tr>
                            <td>
                                <div class="module">
                                    <span class="module-icon">
                                        <i class="bi ${module.icon}"></i>
                                    </span>

                                    ${esc(module.name)}
                                </div>
                            </td>

                            ${permissionColumns.map(column => {
                                const permission = module.permissions.find(
                                    code => code.endsWith(column.suffix)
                                );

                                if (!permission) {
                                    return `
                                        <td>
                                            <span style="color:#d5dbe4">—</span>
                                        </td>
                                    `;
                                }

                                const checked = (
                                    draft[module.id] || []
                                ).includes(permission);

                                const available =
                                    cataloguePermissions.includes(permission);

                                return `
                                    <td class="${
                                        column.suffix === '_APPROUVER'
                                            ? 'approve-cell'
                                            : ''
                                    }">
                                        <input
                                            class="check ${
                                                column.suffix === '_APPROUVER'
                                                    ? 'approve'
                                                    : ''
                                            }"
                                            type="checkbox"
                                            data-module="${module.id}"
                                            data-permission="${permission}"
                                            aria-label="${esc(permission)}"
                                            ${checked ? 'checked' : ''}
                                            ${locked ? 'disabled' : ''}
                                            ${!available ? 'disabled title="Permission absente du catalogue Java"' : ''}
                                        >
                                    </td>
                                `;
                            }).join('')}
                        </tr>
                    `).join('')}
                `).join('');

                permissionBody
                    .querySelectorAll('.check')
                    .forEach(checkbox => {
                        checkbox.addEventListener(
                            'change',
                            onPermissionChange
                        );
                    });
            }

            ['save', 'reset', 'selectAll', 'clearAll'].forEach(id => {
                if (byID(id)) {
                    byID(id).disabled = locked || loadingPermissions;
                    byID(id).style.opacity =
                        locked || loadingPermissions ? '.55' : '1';
                }
            });

            summary();
        }

    function afficherDetailVide() {
            [
                'detailAvatar',
                'detailName',
                'detailEmail',
                'infoFunction',
                'infoLogin',
                'infoPermCount',
                'permSummary'
            ].forEach(id => {
                if (byID(id)) byID(id).textContent = '—';
            });

            if (byID('permBody')) {
                byID('permBody').innerHTML = '';
            }

            [
                'save',
                'reset',
                'selectAll',
                'clearAll',
                'toggleUser',
                'editUser'
            ].forEach(id => {
                if (byID(id)) byID(id).disabled = true;
            });
        }

    function onPermissionChange(event) {
            const checkbox = event.currentTarget;

            const moduleId = checkbox.dataset.module;
            const permission = checkbox.dataset.permission;

            if (!moduleId || !permission) return;

            const current = draft[moduleId] || [];

            if (checkbox.checked) {
                if (!current.includes(permission)) {
                    draft[moduleId] = [...current, permission];
                }
            } else {
                draft[moduleId] = current.filter(
                    code => code !== permission
                );
            }

            summary();
        }

    function summary() {
            const total = countPermissions(draft);

            if (byID('infoPermCount')) {
                byID('infoPermCount').textContent =
                    `${total} permission(s)`;
            }

            if (byID('permSummary')) {
                byID('permSummary').textContent =
                    `${total} permission(s) sélectionnée(s)`;
            }
        }

    async function selectUser(id) {
            const user = users.find(
                item => Number(item.id) === Number(id)
            );

            if (!user) return;

            selected = Number(user.id);
            renderList();

            setBusy('save', true);
            setBusy('selectAll', true);
            setBusy('clearAll', true);
            setBusy('reset', true);

            try {
                await chargerPermissionsUtilisateur(selected);
                renderDetail();
            } catch (error) {
                console.error(error);

                console.log(
                    'Impossible de charger les permissions de cet utilisateur.'
                );
            } finally {
                const currentUser = chosen();
                const locked = !currentUser || isLocked(currentUser);

                setBusy('save', locked);
                setBusy('selectAll', locked);
                setBusy('clearAll', locked);
                setBusy('reset', locked);
            }
        }

    function allPermissions(enable) {
            const user = chosen();

            if (!user || isLocked(user) || loadingPermissions) {
                return;
            }

            const available = new Set(cataloguePermissions);

            modules.forEach(module => {
                draft[module.id] = enable
                    ? module.permissions.filter(
                        permission => available.has(permission)
                    )
                    : [];
            });

            if (byID('permBody')) {
                byID('permBody')
                    .querySelectorAll('.check')
                    .forEach(checkbox => {
                        checkbox.checked = enable &&
                            available.has(checkbox.dataset.permission);
                    });
            }

            summary();
        }

    function resetPermissions() {
            const user = chosen();

            if (!user || isLocked(user) || loadingPermissions) {
                return;
            }

            draft = clone(original);

            if (byID('permBody')) {
                byID('permBody')
                    .querySelectorAll('.check')
                    .forEach(checkbox => {
                        const moduleId = checkbox.dataset.module;
                        const permission = checkbox.dataset.permission;

                        checkbox.checked = (
                            draft[moduleId] || []
                        ).includes(permission);
                    });
            }

            summary();
        }

        // ============================================================
        // 15. ENREGISTRER LES PERMISSIONS DANS LA BASE
        // ============================================================

        async function enregistrerPermissions() {
            const user = chosen();

            if (!user || isLocked(user) || savingPermissions || loadingPermissions) {
                return;
            }

            const permissions = flattenPermissions(draft);
            const allowed = new Set(cataloguePermissions);
            const invalidPermissions = permissions.filter(permission => !allowed.has(permission));

            console.log("permissions" +permissions);
            console.log("invalidPermissions" +invalidPermissions);

            if (invalidPermissions.length) {
                console.log('Certaines permissions ne figurent pas dans le catalogue Java.');
                return;
            }

            savingPermissions = true;
            setBusy('save', true);

            try {
                await apiRequest(
                    ENDPOINTS.permissions(user.id),
                    {
                        method: 'PUT',
                        body: JSON.stringify(permissions)
                    }
                );
                original = clone(draft);
                showToast('success', 'Permissions enregistrées avec succès.');

            } catch (error) {
                console.error(error);
                showToast('danger', 'Erreur lors de l\'enregistrement des permissions.');
            } finally {
                savingPermissions = false;
                const currentUser = chosen();
                setBusy('save', !currentUser || isLocked(currentUser)
                );
            }
        }

            // ============================================================
            // 16. ACTIVER / DÉSACTIVER UN UTILISATEUR
            // ============================================================

            async function toggleActivation() {
                const user = chosen();
                const csrfToken = $('meta[name="_csrf"]').attr('content');
                const csrfHeader = $('meta[name="_csrf_header"]').attr('content');

                if (!user || isLocked(user)) {
                    console.log(
                        'Le compte administrateur principal ne peut pas être désactivé ici.'
                    );
                    return;
                }

                const nextActive = !isActive(user);

                if (!confirm(
                    `Voulez-vous ${nextActive ? 'activer' : 'désactiver'} ce compte ?`
                )) {
                    return;
                }

                setBusy('toggleUser', true);

                $.ajax({
                    type: 'POST',
                    url: ENDPOINTS.activation,
                    data: {
                        actif: nextActive,
                        id: user.id
                    },
                    beforeSend: function(xhr) {
                       xhr.setRequestHeader(csrfHeader, csrfToken);
                   },
                    success: async function () {
                        try {
                            await chargerUtilisateurs();
                            console.log(`Compte ${nextActive ? 'activé' : 'désactivé'} avec succès.`);
                        } catch (error) {
                            console.error(error);
                            console.log('Le statut a peut-être été modifié, mais le rechargement a échoué.');
                        }
                    },
                    error: function (xhr, status, error) {
                        console.error(error);
                        console.log(xhr.responseText || "Impossible de modifier l'état du compte.");
                        setBusy('toggleUser', false);
                    }
                });
            }

            // ============================================================
            // 17. ÉVÉNEMENTS DE L'INTERFACE
            // ============================================================

            byID('userList')?.addEventListener('click', event => {
                const element = event.target.closest('[data-id]');

                if (element) {
                    selectUser(element.dataset.id);
                }
            });

            byID('editUser')?.addEventListener('click', () => {
                const user = chosen();
                if (!user) return;
                // Identifiant
                byID('editId').value = user.id ?? '';
                const firstName = user.firstName ?? '';
                const lastName = user.lastName ?? '';
                if (firstName || lastName) {
                    byID('editFirstName').value = firstName;
                    byID('editLastName').value = lastName;
                } else {
                    const parts = (user.fullName ?? '').trim().split(/\s+/);
                    byID('editFirstName').value = parts.shift() ?? '';
                    byID('editLastName').value = parts.join(' ');
                }
                byID('editUsername').value = user.username ?? user.email ?? '';
                byID('editPhone').value = user.phone ?? '';

                const roleSelect = byID('editRole');
                const roleValue = user.role.replace(' ','_') ?? '';
                roleSelect.value = roleValue;
            });
            byID('supUser')?.addEventListener('click', () => {
                const user = chosen();
                if (!user) return;
                // Identifiant
                byID('userId').value = user.id ?? '';
            });

            byID('userList')?.addEventListener('keydown', event => {
                if (
                    (event.key === 'Enter' || event.key === ' ') &&
                    event.target.matches('[data-id]')
                ) {
                    event.preventDefault();
                    selectUser(event.target.dataset.id);
                }
            });

            byID('userSearch')?.addEventListener('input', renderList);
            byID('statusFilter')?.addEventListener('change', renderList);

            byID('selectAll')?.addEventListener(
                'click',
                () => allPermissions(true)
            );

            byID('clearAll')?.addEventListener(
                'click',
                () => allPermissions(false)
            );

            byID('reset')?.addEventListener(
                'click',
                resetPermissions
            );

            byID('save')?.addEventListener(
                'click',
                enregistrerPermissions
            );

            byID('toggleUser')?.addEventListener(
                'click',
                toggleActivation
            );


            function showToast(type, message) {
                const toast = document.getElementById(`toast-${type}`);
                if (!toast) {
                    console.warn(`Toast introuvable : toast-${type}`);
                    return;
                }

                // Mettre à jour le message
                const msg = toast.querySelector('.message');
                if (msg) {
                    msg.textContent = message;
                }

                // Réinitialiser et afficher le toast
                toast.classList.remove('hide');
                toast.classList.add('show');

                // Animer la barre de progression
                const progress = toast.querySelector('.progress');
                if (progress) {
                    progress.style.transition = 'none';
                    progress.style.width = '100%';

                    // Forcer le navigateur à appliquer la réinitialisation
                    void progress.offsetWidth;

                    progress.style.transition = 'width 3s linear';
                    progress.style.width = '0%';
                }

                // Masquer le toast après 3 secondes
                clearTimeout(toast.hideTimeout);
                toast.hideTimeout = setTimeout(() => {
                    toast.classList.remove('show');
                    toast.classList.add('hide');
                }, 3000);
            }

            async function init() {
                try {
                    await chargerCataloguePermissions();
                    await chargerUtilisateurs();
                } catch (error) {
                    console.error(error);

                    console.log(
                        "Impossible d'initialiser la gestion des permissions. Vérifie les routes API et ta session."
                    );
                }
            }

            init();
        })();