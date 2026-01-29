# MulletProof
[BACKEND](http://softeng.pmf.kg.ac.rs:10000/)

[MOBILNA APLIKACIJA](http://softeng.pmf.kg.ac.rs:10000/apk)

Email: mulletproof68@gmail.com
Lozinka: Mullet123

Dobrodošli na platformu ByStudents4Students, osmišljenu za lakšu komunikaciju između studenata.

## 📋 Preduslovi

### Opšti Preduslovi
- **Git** - za kloniranje repozitorijuma
- **Android Studio**\
  [https://developer.android.com/studio](https://developer.android.com/studio)
- **PostgreSQL 14/15+**\
[https://www.postgresql.org/download/](https://www.postgresql.org/download/)

### Backend Preduslovi
- **.NET 8 SDK** - [Preuzmi ovde](https://dotnet.microsoft.com/download/dotnet/8.0)
- **Visual Studio 2022** ili **Visual Studio Code** sa C# ekstenzijom

### Mobilna Aplikacija Preduslovi
- **Android Studio** (za Android development)

## 🚀 Brzo Pokretanje

### 1. Kloniranje Repozitorijuma

```bash
git clone <repozitorijum_URL>
```

### 2. Backend Setup

U "appsettings.json" podesiti sledeće (file nije potpun, prikazane su linije koda koje moraju imati izmenu):
```jsonc
{
  "AllowedHosts": "*",
  "ConnectionStrings": {
    "DefaultConnection": "Host=localhost;Port=5432;Database=mulletproof_db;Username=mulletproof;Password=Mullettproof1!"
  },

  "CORS": {
    "Urls": [
      "https://localhost:7208",
      "http://10.0.2.2:5050",
      "http://<vasa-lokalna-ip>:5050" //ova adresa se menja u zavisnosti od Vaše IP adrese **u nastavku će biti reči o tome kako da proverite svoju IP adresu
    ]
  },
  "AppSettings": {
    "FrontendUrl": "http://softeng.pmf.kg.ac.rs:10000/api/auth/verify-email/",
    "FrontendBaseUrl": "http://softeng.pmf.kg.ac.rs:10000",
    "ApiBaseUrl": "http://softeng.pmf.kg.ac.rs:10000"
  }
}
```

#### 3. Mobilna aplikacija Setup
U folderu app/src/main/java/com/example/start/shared/api postoji file "RetrofitInstance.kt" i u njemu mora biti podešena sledeća adresa kako biste mogli da pokrenete aplikaciju:
```
public const val BASE_URL = "http://<lokalna-ip-adresa>:5050"
```
**Kako pronaći lokalnu adresu računara:**
- Windows: pokrenuti komandu `ipconfig` u Command Prompt-u i pronaći “IPv4 Address”
- macOS/Linux: koristiti `ifconfig` ili `ip a`

#### 4. Pokretanje Backend-a
U Command Prompt-u na svom računaru pokrenuti sledeće komande respektivno:
```bash
ssh mulletproof@softeng.pmf.kg.ac.rs
```
password je: g3B2iEVA
```bash
cd publish
ASPNETCORE_URLS="http://0.0.0.0:10000" dotnet MulletProof.ByStudents4Students.API.dll
```

#### 5. Pokretanje servisa za validaciju slike
```bash
python -m uvicorn main:app --host 127.0.0.1 --port 8000
```

#### 6. Pokretanje mobilne aplikacije
Mobilnu aplikaciju možete na sledećem linku: (http://softeng.pmf.kg.ac.rs:10001/) 

**Napomena**: Proverite da li su svi preduslovi ispunjeni pre pokretanja projekta. Ako imate problema, proverite troubleshooting sekciju ili otvorite issue na GitLab-u.

