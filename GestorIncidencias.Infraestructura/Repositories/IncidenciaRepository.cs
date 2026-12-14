using GestorIncidencias.Aplicacion.Interfaces;
using GestorIncidencias.Dominio;
using GestorIncidencias.Infraestructura.Data;
using Microsoft.EntityFrameworkCore;

namespace GestorIncidencias.Infraestructura.Repositories;

public class IncidenciaRepository : IIncidenciaRepository
{
    private readonly AppDbContext _context;

    public IncidenciaRepository(AppDbContext context)
    {
        _context = context;
    }

    public async Task<List<Incidencia>> ObtenerTodasAsync()
    {
        return await _context.Incidencias
            .AsNoTracking()
            .ToListAsync();
    }

    public async Task<Incidencia?> ObtenerPorIdAsync(int id)
    {
        return await _context.Incidencias
            .FirstOrDefaultAsync(i => i.Id == id);
    }

    public async Task<Incidencia> CrearAsync(Incidencia incidencia)
    {
        _context.Incidencias.Add(incidencia);
        await _context.SaveChangesAsync();

        return incidencia;
    }

    public async Task ActualizarAsync(Incidencia incidencia)
    {
        _context.Incidencias.Update(incidencia);
        await _context.SaveChangesAsync();
    }

    public async Task EliminarAsync(int id)
    {
        var incidencia = await ObtenerPorIdAsync(id);

        if (incidencia is null)
            throw new KeyNotFoundException("La incidencia no existe.");

        _context.Incidencias.Remove(incidencia);
        await _context.SaveChangesAsync();
    }
}
