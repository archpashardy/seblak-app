const mysql = require("mysql2");

const connection = mysql.createConnection({
  host: "localhost",
  user: "root",
  password: "", // isi password kalau ada (kalau XAMPP biasanya kosong)
  database: "db_seblak_hedon",
});

connection.connect((err) => {
  if (err) {
    console.log("❌ Koneksi gagal:", err.message);
    return;
  }
  console.log("✅ Koneksi berhasil ke db_seblak_hedon!");
});

// test query
connection.query("SELECT NOW() AS waktu_sekarang", (err, results) => {
  if (err) {
    console.log("Query error:", err);
    return;
  }
  console.log("Waktu server:", results);
});

connection.end();
