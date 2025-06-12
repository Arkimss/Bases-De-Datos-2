use bd2_grupo_9;

db.createUser({
  user: "grupo9",
  pwd: "password",
  roles: [ { role: "readWrite", db: "bd2_grupo_9" } ]
});
