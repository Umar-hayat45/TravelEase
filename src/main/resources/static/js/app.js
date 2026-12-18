const $ = (id) => document.getElementById(id);

const money = (n) => "Rs. " + Number(n).toLocaleString("en-PK");


function say(text, isError) {
    $("message").textContent = text;
    $("message").classList.toggle("error", !!isError);

    if (text) {
        $("message").scrollIntoView({ block: "nearest" });
    }
}


function table(rows, onClick, boxId = "result") {
    const box = $(boxId);
    box.replaceChildren();

    if (!rows.length) {
        box.textContent = "No records found.";
        return;
    }

    const t = document.createElement("table");
    const head = t.createTHead().insertRow();

    Object.keys(rows[0]).forEach(k => {
        const th = document.createElement("th");
        th.textContent = k.replace(/_/g, " ");
        head.appendChild(th);
    });

    const body = t.createTBody();

    rows.forEach(r => {
        const tr = body.insertRow();

        Object.entries(r).forEach(([k, v]) => {
            const cell = tr.insertCell();

            if ((k === "Status" || k === "Booking_Status") && v) {
                const badge = document.createElement("span");
                badge.className = "badge " + v;
                badge.textContent = v;
                cell.appendChild(badge);
            } else {
                cell.textContent = v ?? "-";
            }
        });

        if (onClick) {
            tr.onclick = () => {
                [...body.rows].forEach(x => x.classList.remove("selected"));
                tr.classList.add("selected");
                onClick(r);
            };
        }
    });

    box.appendChild(t);
}


function showSql(text) {
    if ($("sql")) {
        $("sql").textContent = text;
    }
}


async function buildInput(field, id) {
    const group = document.createElement("div");
    group.className = "form-group";

    const label = document.createElement("label");
    label.htmlFor = id;
    label.textContent = field.label + (OPTIONAL.includes(field.name) ? "" : " *");

    let input;

    if (field.type === "select" || field.type === "fk") {
        input = document.createElement("select");
        input.add(new Option("Choose...", ""));

        if (field.type === "select") {
            field.extra.forEach(v => input.add(new Option(v, v)));
        } else {
            const e = ENTITIES[field.extra];

            (await api.list(field.extra)).forEach(r => {
                input.add(new Option(r[e.key] + " - " + r[e.show], r[e.key]));
            });
        }
    } else {
        input = document.createElement("input");
        input.type = field.type === "date" ? "date" : "text";

        if (field.type === "int") {
            input.inputMode = "numeric";
        }
    }

    input.id = id;

    if (field.name === "CNIC_Passport_No") {
        input.inputMode = "numeric";
        input.maxLength = 13;
        input.placeholder = "Enter 13 digits";
    }

    if (field.type === "phone") {
        input.inputMode = "numeric";
        input.maxLength = 11;
        input.placeholder = "Enter 11 digits";
    }

    const error = document.createElement("small");

    group.append(label, input, error);

    return group;
}


// Data type checks. Returns the clean value, or throws a readable message.
function check(field, raw) {
    const v = raw.trim();

    if (!v) {
        if (OPTIONAL.includes(field.name)) {
            return null;
        }

        throw new Error("Required");
    }

    if (field.type === "int") {
        if (!/^\d+$/.test(v)) {
            throw new Error("Enter a whole number");
        }

        const n = Number(v);

        if (field.name === "Rating" && (n < 1 || n > 5)) {
            throw new Error("Rating must be 1 to 5");
        }

        if (field.name !== "Experience_Years" && n < 1) {
            throw new Error("Must be at least 1");
        }

        return n;
    }

    if (field.type === "money") {
        if (!/^\d+(\.\d{1,2})?$/.test(v) || Number(v) <= 0) {
            throw new Error("Enter a positive amount");
        }

        return Number(v);
    }

    if (field.type === "fk") {
        return Number(v);
    }

    if (field.type === "email" && !/^[^\s@]+@[^\s@]+\.[^\s@]+$/.test(v)) {
        throw new Error("Invalid email");
    }

    if (field.type === "phone" && !/^[0-9]{11}$/.test(v)) {
        throw new Error("Phone number must contain exactly 11 digits.");
    }

    if (field.name === "CNIC_Passport_No" && !/^[0-9]{13}$/.test(v)) {
        throw new Error("CNIC must contain exactly 13 digits.");
    }

    if (["Name", "Country", "City"].includes(field.name) && !/^[\p{L} .'-]+$/u.test(v)) {
        throw new Error("Letters only");
    }

    return v;
}


function readForm(fields, prefix = "") {
    const row = {};
    let ok = true;

    fields.forEach(field => {
        const input = $(prefix + field.name);
        const error = input.parentElement.querySelector("small");

        try {
            if (input.validity.badInput) {
                throw new Error("Invalid value");
            }

            row[field.name] = check(field, input.value);

            error.textContent = "";
            input.classList.remove("invalid");
        } catch (e) {
            error.textContent = e.message;
            input.classList.add("invalid");
            ok = false;
        }
    });

    if (!ok) {
        say("Please correct the highlighted fields.", true);
    }

    return ok ? row : null;
}


const clearErrors = () => {
    document.querySelectorAll(".form-group small").forEach(s => s.textContent = "");
    document.querySelectorAll(".invalid").forEach(i => i.classList.remove("invalid"));
};


// Runs an action and shows any database or network error on screen.
async function attempt(action, success) {
    try {
        const result = await action();

        say(result?.message || success || "");

    } catch (e) {
        say(e.message, true);
    }
}


// SQL text for the Insert / Update / Delete / Select buttons of one table.
function crudSql(entity) {
    const cols = entity.fields.map(f => f.name);
    const where = entity.table === "Guide_Language"
        ? "Guide_ID = ? AND Language = ?"
        : entity.key + " = ?";

    return [
        "-- Insert button",
        `INSERT INTO ${entity.table} (${cols.join(", ")})\nVALUES (${cols.map(() => "?").join(", ")});`,
        "",
        "-- Update button",
        `UPDATE ${entity.table}\nSET ${cols.map(c => c + " = ?").join(", ")}\nWHERE ${where};`,
        "",
        "-- Delete button",
        `DELETE FROM ${entity.table}\nWHERE ${where};`,
        "",
        "-- Table list",
        `SELECT * FROM ${entity.table};`
    ].join("\n");
}


// Shared by the Search, Reports and Queries pages.
// categories: which groups of queries from the backend this page offers.
function queryPage(categories, groupNames) {
    return async () => {
        const all = (await api.queries()).filter(q => categories.includes(q.category));
        const select = $("qselect");

        categories.forEach(cat => {
            const group = document.createElement("optgroup");
            group.label = groupNames[cat];

            all.filter(q => q.category === cat).forEach(q => {
                group.appendChild(new Option(q.title, q.key));
            });

            select.appendChild(group);
        });

        const current = () => all.find(q => q.key === select.value);

        const refresh = () => {
            const q = current();
            const input = $("qparam");

            input.value = "";
            input.style.display = q.paramType ? "" : "none";
            input.type = q.paramType === "date" ? "date" : "text";
            input.placeholder = q.paramLabel || "";

            showSql(q.sql);
            $("result").replaceChildren();
            say("");
        };

        select.onchange = refresh;
        refresh();

        $("qform").onsubmit = (e) => {
            e.preventDefault();

            const q = current();
            const value = $("qparam").value.trim();

            if (q.paramType) {
                if (!value) {
                    return say("Please enter a value: " + q.paramLabel, true);
                }

                if (q.paramType === "int" && !/^\d+$/.test(value)) {
                    return say("Enter a whole number.", true);
                }

                if (q.paramType === "decimal" && !/^\d+(\.\d+)?$/.test(value)) {
                    return say("Enter a valid number.", true);
                }
            }

            attempt(async () => {
                const result = await api.run(q.key, q.paramType ? value : undefined);

                showSql(result.sql);
                table(result.rows);

                return { message: result.rows.length + " row(s) returned." };
            });
        };
    };
}


const PAGES = {

    async index() {
        const keys = ["dash-customers", "dash-destinations", "dash-packages", "dash-bookings", "dash-revenue"];
        const labels = ["Total customers", "Total destinations", "Total packages", "Total bookings", "Total revenue"];
        const icons = ["\u{1F465}", "\u{1F3D4}️", "\u{1F9F3}", "\u{1F4C5}", "\u{1F4B0}"];

        const results = await Promise.all(keys.map(k => api.run(k)));

        results.forEach((r, i) => {
            const total = r.rows[0].Total;
            const card = document.createElement("div");
            card.className = "stat-card";

            card.innerHTML = '<span class="icon" aria-hidden="true"></span><p></p><h2></h2>';

            card.children[0].textContent = icons[i];
            card.children[1].textContent = labels[i];
            card.children[2].textContent = i === 4 ? money(total) : total;

            $("stats").appendChild(card);
        });

        const recent = await api.run("dash-recent");
        const status = await api.run("dash-status");

        table(recent.rows);
        table(status.rows, null, "result2");

        showSql([...results, recent, status].map(r => r.sql + ";").join("\n\n"));
    },


    async explore() {
        const [places, tours] = await Promise.all([
            api.list("destinations"),
            api.list("packages")
        ]);

        const tile = (icon, title, lines, price, link) => {
            const el = document.createElement("article");
            el.className = "tile";

            const add = (parent, tag, text, cls) => {
                const node = parent.appendChild(document.createElement(tag));

                if (text) {
                    node.textContent = text;
                }

                if (cls) {
                    node.className = cls;
                }

                return node;
            };

            add(el, "div", icon, "cover");

            const body = add(el, "div", "", "tile-body");

            add(body, "h3", title);

            lines.forEach(line => add(body, "p", line));

            if (price) {
                add(body, "strong", price);
            }

            if (link) {
                add(body, "a", "Book Now", "btn").href = link;
            }

            return el;
        };

        const draw = () => {
            const q = $("find").value.toLowerCase();

            const nameOf = (id) =>
                places.find(d => d.Destination_ID === id)?.Destination_Name ?? "";

            $("places").replaceChildren(
                ...places
                    .filter(d =>
                        (d.Destination_Name + " " + d.City + " " + d.Country)
                            .toLowerCase()
                            .includes(q)
                    )
                    .map(d =>
                        tile(
                            "\u{1F3D4}️",
                            d.Destination_Name,
                            [d.City + ", " + d.Country, d.Description ?? ""]
                        )
                    )
            );

            $("tours").replaceChildren(
                ...tours
                    .filter(p =>
                        (p.Package_Name + " " + nameOf(p.Destination_ID))
                            .toLowerCase()
                            .includes(q)
                    )
                    .map(p =>
                        tile(
                            "\u{1F9F3}",
                            p.Package_Name,
                            [nameOf(p.Destination_ID), p.Duration_Days + " days"],
                            money(p.Price),
                            "booking.html?package=" + p.Package_ID
                        )
                    )
            );
        };

        $("find").oninput = draw;

        draw();
    },


    async records() {
        let current, rows = [], selected = null;

        Object.entries(ENTITIES).forEach(([k, e]) => {
            $("entity").add(new Option(e.title, k));
        });

        const idOf = (r) => ENTITIES[current].id
            ? ENTITIES[current].id(r)
            : r[ENTITIES[current].key];

        const draw = () => {
            const q = $("filter").value.toLowerCase();
            selected = null;

            table(
                rows.filter(r =>
                    Object.values(r).join(" ").toLowerCase().includes(q)
                ),
                r => {
                    selected = idOf(r);

                    ENTITIES[current].fields.forEach(x => {
                        $(x.name).value = r[x.name] ?? "";
                    });

                    clearErrors();
                    say("");
                }
            );
        };

        const open = async () => {
            current = $("entity").value;

            $("formTitle").textContent = ENTITIES[current].title;
            showSql(crudSql(ENTITIES[current]));

            const inputs = [];

            for (const field of ENTITIES[current].fields) {
                inputs.push(await buildInput(field, field.name));
            }

            $("fields").replaceChildren(...inputs);

            rows = await api.list(current);

            draw();
        };

        const save = (isUpdate) => {
            if (isUpdate && selected === null) {
                return say("Click a row in the table first.", true);
            }

            const row = readForm(ENTITIES[current].fields);

            if (!row) {
                return;
            }

            if (isUpdate && current === "employees" && row.Manager_ID === Number(selected)) {
                return say("An employee cannot be their own manager.", true);
            }

            attempt(async () => {
                const result = isUpdate
                    ? await api.update(current, selected, row)
                    : await api.insert(current, row);

                await open();

                return result;
            }, isUpdate ? "Record updated." : "Record inserted.");
        };

        $("entity").onchange = () => {
            say("");
            attempt(open);
        };

        $("filter").oninput = draw;

        $("form").onsubmit = (e) => {
            e.preventDefault();
            save(false);
        };

        $("update").onclick = () => save(true);

        $("delete").onclick = () => {
            if (selected === null) {
                return say("Click a row in the table first.", true);
            }

            if (confirm("Delete this record?")) {
                attempt(async () => {
                    const result = await api.remove(current, selected);

                    await open();

                    return result;
                }, "Record deleted.");
            }
        };

        $("form").onreset = () => {
            selected = null;
            clearErrors();
            say("");

            document.querySelectorAll("tr.selected").forEach(x => {
                x.classList.remove("selected");
            });
        };

        await open();
    },


    async booking() {
        const pick = (t, names) =>
            ENTITIES[t].fields.filter(x => names.includes(x.name));

        const customer = ENTITIES.customers.fields;

        const booking = pick("bookings", [
            "Package_ID",
            "Booking_Date",
            "Number_of_People"
        ]);

        const payment = pick("payments", [
            "Amount",
            "Payment_Method"
        ]);

        showSql(
`-- Create Booking button: one transaction (all 3 steps succeed or none are saved)
START TRANSACTION;

SELECT Customer_ID, Name FROM Customer WHERE CNIC_Passport_No = ?;   -- reuse an existing customer

INSERT INTO Customer (Name, CNIC_Passport_No, Phone, Email, Address)  -- only if the CNIC is new
VALUES (?, ?, ?, ?, ?);

INSERT INTO Booking (Customer_ID, Package_ID, Booking_Date, Number_of_People, Booking_Status)
VALUES (?, ?, ?, ?, 'Pending');

INSERT INTO Payment (Booking_ID, Payment_Date, Amount, Payment_Method)
VALUES (LAST_INSERT_ID(), ?, ?, ?);   -- trigger rejects payments above the booking total

COMMIT;`);

        for (const field of [...customer, ...booking, ...payment]) {
            $("fields").appendChild(await buildInput(field, field.name));
        }

        // Live CNIC and phone validation
        for (const field of customer) {
            if (field.name !== "CNIC_Passport_No" && field.name !== "Phone") {
                continue;
            }

            const input = $(field.name);
            const error = input.parentElement.querySelector("small");

            input.addEventListener("input", () => {
                if (!input.value.trim()) {
                    error.textContent = "";
                    input.classList.remove("invalid");
                    return;
                }

                try {
                    check(field, input.value);
                    error.textContent = "";
                    input.classList.remove("invalid");
                } catch (e) {
                    error.textContent = e.message;
                    input.classList.add("invalid");
                }
            });
        }

        const packages = await api.list("packages");
        const chosen = new URLSearchParams(location.search).get("package");

        const total = () => {
            const p = packages.find(
                x => x.Package_ID === Number($("Package_ID").value)
            );

            return p
                ? p.Price * (Number($("Number_of_People").value) || 0)
                : 0;
        };

        $("form").oninput = () => {
            $("total").textContent = money(total());
        };

        if (packages.some(p => String(p.Package_ID) === chosen)) {
            $("Package_ID").value = chosen;
            $("total").textContent = money(total());
        }

        $("form").onreset = () => {
            clearErrors();
            say("");
            $("total").textContent = money(0);
        };

        $("form").onsubmit = (e) => {
            e.preventDefault();

            const all = readForm([...customer, ...booking, ...payment]);

            if (!all) {
                return;
            }

            if (all.Amount > total()) {
                return say("Amount cannot be more than the total.", true);
            }

            const take = (fields) =>
                Object.fromEntries(fields.map(x => [x.name, all[x.name]]));

            const today = new Date().toLocaleDateString("en-CA");

            attempt(async () => {
                const result = await api.book({
                    customer: take(customer),
                    booking: {
                        ...take(booking),
                        Booking_Status: "Pending"
                    },
                    payment: {
                        ...take(payment),
                        Payment_Date: today
                    }
                });

                $("form").reset();
                say(result.message);

                return result;
            });
        };
    },


    search: queryPage(["Search", "Filter"], {
        Search: "Search by ID / name",
        Filter: "Filter"
    }),

    reports: queryPage(["Report"], {
        Report: "Reports"
    }),

    queries: queryPage(["Advanced", "Search", "Filter", "Report", "Dashboard"], {
        Advanced: "Joins, subqueries, views, procedures, functions",
        Search: "Search queries",
        Filter: "Filter queries",
        Report: "Report queries",
        Dashboard: "Dashboard queries"
    })
};


$("mode").textContent = "MySQL: TravelEaseDB";

PAGES[document.body.dataset.page]().catch(e => say(e.message, true));
