// All data comes from the Spring Boot backend, which runs the SQL on MySQL.
const BASE = "/api";

async function http(path, method = "GET", body) {
    let res;

    try {
        res = await fetch(BASE + path, {
            method,
            headers: { "Content-Type": "application/json" },
            body: body && JSON.stringify(body)
        });
    } catch (e) {
        throw new Error(
            "Cannot reach the server. Start the Spring Boot application and open http://localhost:8080"
        );
    }

    const text = await res.text();

    if (!res.ok) {
        let message = text;

        try {
            const json = JSON.parse(text);
            message = json.message || json.error || text;
        } catch (e) { /* plain text error */ }

        throw new Error(message || "Request failed (" + res.status + ")");
    }

    return text ? JSON.parse(text) : null;
}

const api = {
    // SELECT * FROM table
    list:   (t) => http("/" + t),

    // INSERT, UPDATE, DELETE
    insert: (t, row) => http("/" + t, "POST", row),
    update: (t, id, row) => http(`/${t}/${id}`, "PUT", row),
    remove: (t, id) => http(`/${t}/${id}`, "DELETE"),

    // Customer + Booking + Payment in one database transaction
    book:   (data) => http("/booking-requests", "POST", data),

    // Queries behind the buttons (the backend sends the SQL text and the rows)
    queries: () => http("/queries"),
    run: (key, value) =>
        http("/queries/" + key + (value === undefined ? "" : "?value=" + encodeURIComponent(value)))
};
