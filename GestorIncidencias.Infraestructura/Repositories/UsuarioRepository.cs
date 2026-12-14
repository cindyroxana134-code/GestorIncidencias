using GestorIncidencias.Aplicacion.Interfaces;
using GestorIncidencias.Dominio;
using GestorIncidencias.Infraestructura.Data;
using Microsoft.EntityFrameworkCore;

namespace GestorIncidencias.Infraestructura.Repositories;

public class UsuarioRepository : IUsuarioRepository
{
    private readonly AppDbContext _context;

    public UsuarioRepository(AppDbContext context)
    {
        _context = context;
    }

    public async Task<Usuario?> ObtenerPorCorreoAsync(string correo)
    {
        return await _context.Usuarios
            .FirstOrDefaultAsync(u => u.Correo == correo);
    }
}
