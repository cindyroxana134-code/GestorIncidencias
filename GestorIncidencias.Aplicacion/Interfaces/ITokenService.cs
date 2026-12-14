namespace GestorIncidencias.Aplicacion.Interfaces;

public interface ITokenService
{
    string GenerarToken(int usuarioId, string correo);
}
