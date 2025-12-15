using Microsoft.EntityFrameworkCore;
using Microsoft.EntityFrameworkCore.Metadata.Builders;
using MulletProof.ByStudents4Students.Domain.Entities.Universities;

namespace MulletProof.ByStudents4Students.Infrastructure.Data.Configurations
{
    public class FacultyConfiguration : IEntityTypeConfiguration<Faculty>
    {
        public void Configure(EntityTypeBuilder<Faculty> builder)
        {
            builder.ToTable("faculties");

            builder.HasKey(u => u.Id);

            builder.Property(u => u.Name)
                .IsRequired();

            builder.HasIndex(u => u.Name)
                .IsUnique();

            builder.Property(f => f.EmailDomain)
                .IsRequired();

            builder.HasMany(f => f.StudyPrograms)
                .WithOne()
                .HasForeignKey(sp => sp.FacultyId)
                .OnDelete(DeleteBehavior.Restrict);

            var ubId = Guid.Parse("867C90C5-9187-44CE-809A-C50CE854B3B7");
            var unsId = Guid.Parse("99F90973-C929-4F35-9D2D-F2CF3913BBA4");
            var uniId = Guid.Parse("79B22FC5-3D0C-481C-A176-5DD3C260AEC5");
            var ukgId = Guid.Parse("97795F66-DC41-4622-8C01-050CF3590FA9");
            var uprId = Guid.Parse("EA9D1A2C-E179-4EFD-AF3D-32EB3A833B20");
            var kpuId = Guid.Parse("35D854E8-2A71-4DB4-9CE4-2AD5C6AB2E16");
            var uoId = Guid.Parse("3CAD6A5E-8E83-4EB9-9156-E0B2479651D0");
            var dunpId = Guid.Parse("1FB9FC64-7024-4FA7-B107-78AB7049905A");

            var fPmfgKgId = Guid.Parse("11111111-1111-1111-1111-111111111111");
            var fPravniKgId = Guid.Parse("22222222-2222-2222-2222-222222222222");
            var fEkonKgId = Guid.Parse("33333333-3333-3333-3333-333333333333");
            var fMasKgId = Guid.Parse("44444444-4444-4444-4444-444444444444");
            var fFtnKgId = Guid.Parse("55555555-5555-5555-5555-555555555555");
            var fPedJagId = Guid.Parse("66666666-6666-6666-6666-666666666666");
            var fFilUmKgId = Guid.Parse("77777777-7777-7777-7777-777777777777");
            var fMedKgId = Guid.Parse("88888888-8888-8888-8888-888888888888");

            var fEtfBgId = Guid.Parse("AAAAAAA1-AAAA-AAAA-AAAA-AAAAAAAAAAAA");
            var fPmfgNsId = Guid.Parse("BBBBBBB2-BBBB-BBBB-BBBB-BBBBBBBBBBBB");
            var fElfakNiId = Guid.Parse("CCCCCCC3-CCCC-CCCC-CCCC-CCCCCCCCCCCC");
            var fKpuId = Guid.Parse("DDDDDDD4-DDDD-DDDD-DDDD-DDDDDDDDDDDD");
            var fVaId = Guid.Parse("EEEEEEE5-EEEE-EEEE-EEEE-EEEEEEEEEEEE");
            var fDunpId = Guid.Parse("FFFFFFF6-FFFF-FFFF-FFFF-FFFFFFFFFFFF");

            // UNIVERSITY OF BELGRADE – FACULTY IDs
            var fPmfgBgId = Guid.Parse("A2A2A2A2-2222-2222-2222-A2A2A2A2A2A2");
            var fMatfBgId = Guid.Parse("A3A3A3A3-3333-3333-3333-A3A3A3A3A3A3");
            var fFtnBgId = Guid.Parse("A4A4A4A4-4444-4444-4444-A4A4A4A4A4A4");
            var fPravniBgId = Guid.Parse("A5A5A5A5-5555-5555-5555-A5A5A5A5A5A5");
            var fEkonBgId = Guid.Parse("A6A6A6A6-6666-6666-6666-A6A6A6A6A6A6");
            var fMedBgId = Guid.Parse("A7A7A7A7-7777-7777-7777-A7A7A7A7A7A7");
            var fStomBgId = Guid.Parse("A8A8A8A8-8888-8888-8888-A8A8A8A8A8A8");
            var fFarmBgId = Guid.Parse("A9A9A9A9-9999-9999-9999-A9A9A9A9A9A9");
            var fSaobBgId = Guid.Parse("B1B1B1B1-1111-2222-3333-B1B1B1B1B1B1");
            var fMasBgId = Guid.Parse("B2B2B2B2-2222-3333-4444-B2B2B2B2B2B2");
            var fArhBgId = Guid.Parse("B3B3B3B3-3333-4444-5555-B3B3B3B3B3B3");
            var fGradBgId = Guid.Parse("B4B4B4B4-4444-5555-6666-B4B4B4B4B4B4");
            var fFpuBgId = Guid.Parse("B5B5B5B5-5555-6666-7777-B5B5B5B5B5B5");
            var fFilBgId = Guid.Parse("B6B6B6B6-6666-7777-8888-B6B6B6B6B6B6");

            builder.HasData(

                // =============================
                // UNIVERSITY OF KRAGUJEVAC
                // =============================

                new Faculty
                {
                    Id = fPmfgKgId,
                    Name = "Prirodno-matematički fakultet Kragujevac",
                    EmailDomain = "pmf.kg.ac.rs",
                    UniversityId = ukgId
                },
                new Faculty
                {
                    Id = fPravniKgId,
                    Name = "Pravni fakultet Kragujevac",
                    EmailDomain = "jura.kg.ac.rs",
                    UniversityId = ukgId
                },
                new Faculty
                {
                    Id = fEkonKgId,
                    Name = "Ekonomski fakultet Kragujevac",
                    EmailDomain = "ekfak.kg.ac.rs",
                    UniversityId = ukgId
                },
                new Faculty
                {
                    Id = fMasKgId,
                    Name = "Mašinski fakultet Kragujevac",
                    EmailDomain = "mfkg.kg.ac.rs",
                    UniversityId = ukgId
                },
                new Faculty
                {
                    Id = fFtnKgId,
                    Name = "Fakultet tehničkih nauka Čačak",
                    EmailDomain = "ftn.kg.ac.rs",
                    UniversityId = ukgId
                },
                new Faculty
                {
                    Id = fPedJagId,
                    Name = "Pedagoški fakultet u Jagodini",
                    EmailDomain = "pefja.kg.ac.rs",
                    UniversityId = ukgId
                },
                new Faculty
                {
                    Id = fFilUmKgId,
                    Name = "Filološko-umetnički fakultet Kragujevac",
                    EmailDomain = "filum.kg.ac.rs",
                    UniversityId = ukgId
                },
                new Faculty
                {
                    Id = fMedKgId,
                    Name = "Fakultet medicinskih nauka Kragujevac",
                    EmailDomain = "medf.kg.ac.rs",
                    UniversityId = ukgId
                },

                // =============================
                // BELGRADE
                // =============================

                new Faculty
                {
                    Id = fEtfBgId,
                    Name = "Elektrotehnički fakultet Beograd",
                    EmailDomain = "etf.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fPmfgBgId,
                    Name = "Fizički fakultet Beograd",
                    EmailDomain = "ff.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fMatfBgId,
                    Name = "Matematički fakultet Beograd",
                    EmailDomain = "matf.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fFtnBgId,
                    Name = "Fakultet tehničkih nauka Beograd",
                    EmailDomain = "ftn.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fPravniBgId,
                    Name = "Pravni fakultet Beograd",
                    EmailDomain = "ius.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fEkonBgId,
                    Name = "Ekonomski fakultet Beograd",
                    EmailDomain = "ekof.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fMedBgId,
                    Name = "Medicinski fakultet Beograd",
                    EmailDomain = "med.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fStomBgId,
                    Name = "Stomatološki fakultet Beograd",
                    EmailDomain = "stomf.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fFarmBgId,
                    Name = "Farmaceutski fakultet Beograd",
                    EmailDomain = "pharmacy.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fMasBgId,
                    Name = "Mašinski fakultet Beograd",
                    EmailDomain = "mas.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fSaobBgId,
                    Name = "Saobraćajni fakultet Beograd",
                    EmailDomain = "sf.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fArhBgId,
                    Name = "Arhitektonski fakultet Beograd",
                    EmailDomain = "arh.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fGradBgId,
                    Name = "Građevinski fakultet Beograd",
                    EmailDomain = "grf.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fFpuBgId,
                    Name = "Fakultet primenjenih umetnosti Beograd",
                    EmailDomain = "fpu.bg.ac.rs",
                    UniversityId = ubId
                },
                new Faculty
                {
                    Id = fFilBgId,
                    Name = "Filozofski fakultet Beograd",
                    EmailDomain = "f.bg.ac.rs",
                    UniversityId = ubId
                },

                // =============================
                // NOVI SAD
                // =============================

                new Faculty
                {
                    Id = fPmfgNsId,
                    Name = "Prirodno-matematički fakultet Novi Sad",
                    EmailDomain = "pmf.uns.ac.rs",
                    UniversityId = unsId
                },

                // =============================
                // NIŠ
                // =============================

                new Faculty
                {
                    Id = fElfakNiId,
                    Name = "Elektronski fakultet Niš",
                    EmailDomain = "elfak.ni.ac.rs",
                    UniversityId = uniId
                },

                // =============================
                // KPU
                // =============================

                new Faculty
                {
                    Id = fKpuId,
                    Name = "Kriminalističko-policijski univerzitet",
                    EmailDomain = "kpu.edu.rs",
                    UniversityId = kpuId
                },

                // =============================
                // UNIVERSITY OF DEFENCE
                // =============================

                new Faculty
                {
                    Id = fVaId,
                    Name = "Vojna akademija",
                    EmailDomain = "va.mod.gov.rs",
                    UniversityId = uoId
                },

                // =============================
                // DUNP
                // =============================

                new Faculty
                {
                    Id = fDunpId,
                    Name = "Državni univerzitet u Novom Pazaru",
                    EmailDomain = "np.ac.rs",
                    UniversityId = dunpId
                }
            );
        }
    }
}