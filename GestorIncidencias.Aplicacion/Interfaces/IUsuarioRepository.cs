using GestorIncidencias.Dominio;

namespace GestorIncidencias.Aplicacion.Interfaces;

public interface IUsuarioRepository
{
    Task<Usuario?> ObtenerPorCorreoAsync(string correo);
}
