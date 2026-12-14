using GestorIncidencias.Dominio;

namespace GestorIncidencias.Aplicacion.Interfaces;

public interface IIncidenciaRepository
{
    Task<List<Incidencia>> ObtenerTodasAsync();

    Task<Incidencia?> ObtenerPorIdAsync(int id);

    Task<Incidencia> CrearAsync(Incidencia incidencia);

    Task ActualizarAsync(Incidencia incidencia);

    Task EliminarAsync(int id);
}
