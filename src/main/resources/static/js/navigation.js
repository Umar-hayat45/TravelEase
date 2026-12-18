document.addEventListener("DOMContentLoaded", function () {

    // Highlight current page
    const currentPage = window.location.pathname.split("/").pop();

    document.querySelectorAll(".sidebar .nav-link").forEach(link => {
        link.classList.remove("active");

        if (link.getAttribute("href") === currentPage) {
            link.classList.add("active");
        }
    });


    // Create mobile menu button
    const sidebar = document.querySelector(".sidebar");
    const nav = sidebar.querySelector("nav");

    const menuButton = document.createElement("button");
    menuButton.className = "mobile-menu-btn";
    menuButton.textContent = "☰ Menu";
    menuButton.type = "button";

    sidebar.insertBefore(menuButton, nav);

    menuButton.addEventListener("click", function () {
        sidebar.classList.toggle("mobile-open");

        menuButton.textContent = sidebar.classList.contains("mobile-open")
            ? "✕ Close Menu"
            : "☰ Menu";
    });

});