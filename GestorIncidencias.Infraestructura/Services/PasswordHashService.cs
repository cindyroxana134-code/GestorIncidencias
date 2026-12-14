using GestorIncidencias.Aplicacion.Interfaces;
using GestorIncidencias.Dominio;
using Microsoft.AspNetCore.Identity;

namespace GestorIncidencias.Infraestructura.Services;

public class PasswordHashService : IPasswordHashService
{
    private readonly PasswordHasher<Usuario> _hasher = new();

    public string HashPassword(string password)
    {
        var usuario = new Usuario();

        return _hasher.HashPassword(usuario, password);
    }

    public bool VerificarPassword(string password, string passwordHash)
    {
        var usuario = new Usuario();

        var resultado = _hasher.VerifyHashedPassword(
            usuario,
            passwordHash,
            password
        );

        return resultado != PasswordVerificationResult.Failed;
    }
}
