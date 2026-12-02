/**
 * Notification toast réutilisable (bas à droite), avec icônes Font Awesome.
 * notify('success', 'Message') ou notify('danger', 'Message').
 */
function notify(type, message) {
    const icons = { success: "fa-check-double", danger: "fa-triangle-exclamation" };
    const toast = document.createElement("div");
    toast.className = "toast toast-" + (type === "success" ? "success" : "danger");
    toast.setAttribute("role", "alert");

    const content = document.createElement("div");
    content.className = "content";

    const closeBtn = document.createElement("button");
    closeBtn.className = "close-btn";
    closeBtn.setAttribute("aria-label", "Close");
    closeBtn.innerHTML = "&times;";

    const iconCircle = document.createElement("div");
    iconCircle.className = "icon-circle";
    iconCircle.setAttribute("aria-hidden", "true");
    const icon = document.createElement("i");
    icon.className = "fa fa-solid " + (icons[type] || icons.danger);
    iconCircle.appendChild(icon);

    const msg = document.createElement("div");
    msg.className = "message text-center";
    msg.textContent = message;

    content.appendChild(closeBtn);
    content.appendChild(iconCircle);
    content.appendChild(msg);

    const bar = document.createElement("div");
    bar.className = "progress-bar";
    const progress = document.createElement("div");
    progress.className = "progress";
    bar.appendChild(progress);

    toast.appendChild(content);
    toast.appendChild(bar);
    document.body.appendChild(toast);

    const close = function () {
        toast.classList.remove("show");
        toast.classList.add("hide");
        setTimeout(function () { toast.remove(); }, 500);
    };

    closeBtn.addEventListener("click", close);
    requestAnimationFrame(function () { toast.classList.add("show"); });
    setTimeout(close, 5000);
}
