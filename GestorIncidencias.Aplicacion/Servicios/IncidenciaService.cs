using GestorIncidencias.Aplicacion.Interfaces;
using GestorIncidencias.Dominio;

namespace GestorIncidencias.Aplicacion.Servicios;

public class IncidenciaService
{
    private readonly IIncidenciaRepository _repository;

    public IncidenciaService(IIncidenciaRepository repository)
    {
        _repository = repository;
    }

    public async Task<List<Incidencia>> ObtenerTodasAsync()
    {
        return await _repository.ObtenerTodasAsync();
    }

    public async Task<Incidencia?> ObtenerPorIdAsync(int id)
    {
        return await _repository.ObtenerPorIdAsync(id);
    }

    public async Task<Incidencia> CrearAsync(Incidencia incidencia)
    {
        ValidarIncidencia(incidencia);
        return await _repository.CrearAsync(incidencia);
    }

    public async Task ActualizarAsync(Incidencia incidencia)
    {
        ValidarIncidencia(incidencia);
        await _repository.ActualizarAsync(incidencia);
    }

    public async Task EliminarAsync(int id)
    {
        await _repository.EliminarAsync(id);
    }

    private static void ValidarIncidencia(Incidencia incidencia)
    {
        if (string.IsNullOrWhiteSpace(incidencia.Titulo))
            throw new ArgumentException("El título es obligatorio.");

        if (string.IsNullOrWhiteSpace(incidencia.Descripcion))
            throw new ArgumentException("La descripción es obligatoria.");

        if (incidencia.Estado?.Trim().Equals("Abierta", StringComparison.OrdinalIgnoreCase) != true &&
            incidencia.Estado?.Trim().Equals("Resuelta", StringComparison.OrdinalIgnoreCase) != true)
            throw new ArgumentException("El estado debe ser Abierta o Resuelta.");

        incidencia.Estado = incidencia.Estado.Trim();
    }
}
