
// One definition per table.
// Field: [column, type, options]
// Types: text, int, money, date, email, phone, select, fk

const f = (name, type = "text", extra) => ({
    name,
    type,
    extra,
    label: name.replace(/_/g, " ")
});

const ENTITIES = {

    customers: {
        table: "Customer",
        title: "Customer",
        key: "Customer_ID",
        show: "Name",
        fields: [
            f("Name"),
            f("CNIC_Passport_No"),
            f("Phone", "phone"),
            f("Email", "email"),
            f("Address")
        ]
    },

    destinations: {
        table: "Destination",
        title: "Destination",
        key: "Destination_ID",
        show: "Destination_Name",
        fields: [
            f("Destination_Name"),
            f("Country"),
            f("City"),
            f("Description")
        ]
    },

    packages: {
        table: "Tour_Package",
        title: "Tour Package",
        key: "Package_ID",
        show: "Package_Name",
        fields: [
            f("Destination_ID", "fk", "destinations"),
            f("Package_Name"),
            f("Duration_Days", "int"),
            f("Price", "money")
        ]
    },

    hotels: {
        table: "Hotel",
        title: "Hotel",
        key: "Hotel_ID",
        show: "Hotel_Name",
        fields: [
            f("Destination_ID", "fk", "destinations"),
            f("Hotel_Name"),
            f("Contact_No", "phone"),
            f("Rating", "int")
        ]
    },

    transports: {
        table: "Transportation",
        title: "Transportation",
        key: "Transport_ID",
        show: "Provider_Name",
        fields: [
            f("Package_ID", "fk", "packages"),
            f("Transport_Type", "select", [
                "Bus",
                "Coaster",
                "Car",
                "Flight",
                "Train"
            ]),
            f("Provider_Name"),
            f("Departure"),
            f("Arrival"),
            f("Fare", "money")
        ]
    },

    employees: {
        table: "Employee",
        title: "Employee",
        key: "Employee_ID",
        show: "Name",
        fields: [
            f("Name"),
            f("Job_Title"),
            f("Phone", "phone"),
            f("Hire_Date", "date"),
            f("Salary", "money"),
            f("Manager_ID", "fk", "employees")
        ]
    },

   guides: {
        table: "Tour_Guide",
    title: "Tour Guide", key: "Guide_ID", show: "Guide_ID",
    fields: [
        f("Employee_ID", "fk", "employees"),
        f("Experience_Years", "int")
    ]
},

    packageGuides: {
        table: "Package_Guide",
        title: "Package Guide",
        key: "Assignment_ID",
        show: "Assignment_ID",
        fields: [
            f("Package_ID", "fk", "packages"),
            f("Guide_ID", "fk", "guides"),
            f("Assigned_Date", "date")
        ]
    },

    bookings: {
        table: "Booking",
        title: "Booking",
        key: "Booking_ID",
        show: "Booking_ID",
        fields: [
            f("Customer_ID", "fk", "customers"),
            f("Package_ID", "fk", "packages"),
            f("Booking_Date", "date"),
            f("Number_of_People", "int"),
            f("Booking_Status", "select", [
                "Pending",
                "Confirmed",
                "Cancelled"
            ])
        ]
    },

    payments: {
        table: "Payment",
        title: "Payment",
        key: "Payment_ID",
        show: "Payment_ID",
        fields: [
            f("Booking_ID", "fk", "bookings"),
            f("Payment_Date", "date"),
            f("Amount", "money"),
            f("Payment_Method", "select", [
                "Cash",
                "Card",
                "Bank Transfer"
            ])
        ]
    },

    reviews: {
        table: "Review",
        title: "Review",
        key: "Review_ID",
        show: "Review_ID",
        fields: [
            f("Customer_ID", "fk", "customers"),
            f("Destination_ID", "fk", "destinations"),
            f("Rating", "int"),
            f("Comments"),
            f("Review_Date", "date")
        ]
    },

    guideLanguages: {
        table: "Guide_Language",
    title: "Guide Language",
    key: "Guide_ID",
    id: (r) => r.Guide_ID + "/" + encodeURIComponent(r.Language),
    show: "Language",
    fields: [
        f("Guide_ID", "fk", "guides"),
        f("Language")
    ]
}
};

const OPTIONAL = [
    "Email",
    "Address",
    "Description",
    "Manager_ID",
    "Comments"
];
