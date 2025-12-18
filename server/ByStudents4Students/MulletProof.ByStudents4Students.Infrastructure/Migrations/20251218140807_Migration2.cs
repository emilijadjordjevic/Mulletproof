using Microsoft.EntityFrameworkCore.Migrations;

#nullable disable

#pragma warning disable CA1814 // Prefer jagged arrays over multidimensional

namespace MulletProof.ByStudents4Students.Infrastructure.Migrations
{
    /// <inheritdoc />
    public partial class Migration2 : Migration
    {
        /// <inheritdoc />
        protected override void Up(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_Options_Category_CategoryId",
                table: "Options");

            migrationBuilder.DropForeignKey(
                name: "FK_user_options_Options_OptionId",
                table: "user_options");

            migrationBuilder.DropPrimaryKey(
                name: "PK_Options",
                table: "Options");

            migrationBuilder.DropPrimaryKey(
                name: "PK_Category",
                table: "Category");

            migrationBuilder.RenameTable(
                name: "Options",
                newName: "options");

            migrationBuilder.RenameTable(
                name: "Category",
                newName: "categories");

            migrationBuilder.RenameIndex(
                name: "IX_Options_CategoryId",
                table: "options",
                newName: "IX_options_CategoryId");

            migrationBuilder.AddColumn<string>(
                name: "ImageUrl",
                table: "options",
                type: "text",
                nullable: false,
                defaultValue: "");

            migrationBuilder.AddPrimaryKey(
                name: "PK_options",
                table: "options",
                column: "Id");

            migrationBuilder.AddPrimaryKey(
                name: "PK_categories",
                table: "categories",
                column: "Id");

            migrationBuilder.InsertData(
                table: "categories",
                columns: new[] { "Id", "Name" },
                values: new object[,]
                {
                    { 1, "Tipovi aktivnosti" },
                    { 2, "Akademska interesovanja" },
                    { 3, "Stil učenja/druženja" }
                });

            migrationBuilder.InsertData(
                table: "options",
                columns: new[] { "Id", "CategoryId", "ImageUrl", "Name" },
                values: new object[,]
                {
                    { 1, 1, "uploads/aktivnosti/ucenje.svg", "Učenje" },
                    { 2, 1, "uploads/aktivnosti/projekti.svg", "Projekti" },
                    { 3, 1, "uploads/aktivnosti/kafa.svg", "Kafa" },
                    { 4, 1, "uploads/aktivnosti/bioskop.svg", "Bioskop" },
                    { 5, 1, "uploads/aktivnosti/sport.svg", "Sport" },
                    { 6, 1, "uploads/aktivnosti/muzika.svg", "Muzika" },
                    { 7, 1, "uploads/aktivnosti/shopping.svg", "Shopping" },
                    { 8, 1, "uploads/aktivnosti/restoran.svg", "Restoran" },
                    { 9, 1, "uploads/aktivnosti/igrice.svg", "Igrice" },
                    { 10, 2, "uploads/aktivnosti/matematika.svg", "Matematika" },
                    { 11, 2, "uploads/aktivnosti/informatika.svg", "Informatika" },
                    { 12, 2, "uploads/aktivnosti/programiranje.svg", "Programiranje" },
                    { 13, 2, "uploads/aktivnosti/ekonomija.svg", "Ekonomija" },
                    { 14, 2, "uploads/aktivnosti/medicina.svg", "Medicina" },
                    { 15, 2, "uploads/aktivnosti/hemija.svg", "Hemija" },
                    { 16, 2, "uploads/aktivnosti/pravo.svg", "Pravo" },
                    { 17, 2, "uploads/aktivnosti/umetnost.svg", "Umetnost" },
                    { 18, 2, "uploads/aktivnosti/geografija.svg", "Geografija" },
                    { 19, 2, "uploads/aktivnosti/fizika.svg", "Fizika" },
                    { 20, 2, "uploads/aktivnosti/jezici.svg", "Jezici" },
                    { 21, 3, "uploads/aktivnosti/mala_grupa.svg", "Mala grupa" },
                    { 22, 3, "uploads/aktivnosti/veca_grupa.svg", "Veća grupa" },
                    { 23, 3, "uploads/aktivnosti/online.svg", "Online" },
                    { 24, 3, "uploads/aktivnosti/uzivo.svg", "Uživo" },
                    { 25, 3, "uploads/aktivnosti/1_na_1.svg", "1 na 1" },
                    { 26, 3, "uploads/aktivnosti/tim.svg", "Tim" },
                    { 27, 3, "uploads/aktivnosti/hibridno.svg", "Hibridno" },
                    { 28, 3, "uploads/aktivnosti/radionica.svg", "Radionica" }
                });

            migrationBuilder.AddForeignKey(
                name: "FK_options_categories_CategoryId",
                table: "options",
                column: "CategoryId",
                principalTable: "categories",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_user_options_options_OptionId",
                table: "user_options",
                column: "OptionId",
                principalTable: "options",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);
            
            }



        /// <inheritdoc />
        protected override void Down(MigrationBuilder migrationBuilder)
        {
            migrationBuilder.DropForeignKey(
                name: "FK_options_categories_CategoryId",
                table: "options");

            migrationBuilder.DropForeignKey(
                name: "FK_user_options_options_OptionId",
                table: "user_options");

            migrationBuilder.DropPrimaryKey(
                name: "PK_options",
                table: "options");

            migrationBuilder.DropPrimaryKey(
                name: "PK_categories",
                table: "categories");

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 1);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 2);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 3);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 4);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 5);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 6);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 7);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 8);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 9);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 10);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 11);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 12);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 13);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 14);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 15);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 16);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 17);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 18);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 19);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 20);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 21);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 22);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 23);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 24);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 25);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 26);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 27);

            migrationBuilder.DeleteData(
                table: "options",
                keyColumn: "Id",
                keyValue: 28);

            migrationBuilder.DeleteData(
                table: "categories",
                keyColumn: "Id",
                keyValue: 1);

            migrationBuilder.DeleteData(
                table: "categories",
                keyColumn: "Id",
                keyValue: 2);

            migrationBuilder.DeleteData(
                table: "categories",
                keyColumn: "Id",
                keyValue: 3);

            migrationBuilder.DropColumn(
                name: "ImageUrl",
                table: "options");

            migrationBuilder.RenameTable(
                name: "options",
                newName: "Options");

            migrationBuilder.RenameTable(
                name: "categories",
                newName: "Category");

            migrationBuilder.RenameIndex(
                name: "IX_options_CategoryId",
                table: "Options",
                newName: "IX_Options_CategoryId");

            migrationBuilder.AddPrimaryKey(
                name: "PK_Options",
                table: "Options",
                column: "Id");

            migrationBuilder.AddPrimaryKey(
                name: "PK_Category",
                table: "Category",
                column: "Id");

            migrationBuilder.AddForeignKey(
                name: "FK_Options_Category_CategoryId",
                table: "Options",
                column: "CategoryId",
                principalTable: "Category",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);

            migrationBuilder.AddForeignKey(
                name: "FK_user_options_Options_OptionId",
                table: "user_options",
                column: "OptionId",
                principalTable: "Options",
                principalColumn: "Id",
                onDelete: ReferentialAction.Cascade);
   
        }
    }
}
