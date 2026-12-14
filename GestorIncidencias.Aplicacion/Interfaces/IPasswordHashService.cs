namespace GestorIncidencias.Aplicacion.Interfaces;

public interface IPasswordHashService
{
    string HashPassword(string password);

    bool VerificarPassword(string password, string passwordHash);
}
