using GestorIncidencias.Dominio;
using Microsoft.EntityFrameworkCore;

namespace GestorIncidencias.Infraestructura.Data;

public class AppDbContext : DbContext
{
    public AppDbContext(DbContextOptions<AppDbContext> options)
        : base(options)
    {
    }

    public DbSet<Incidencia> Incidencias { get; set; }

    public DbSet<Usuario> Usuarios { get; set; }
}
