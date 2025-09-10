db.createUser({
    user: "tori",
    pwd: "psw0227!",
    roles: [
        { role: "root", db: "user_info_db" }
    ]
});