using GestorIncidencias.Aplicacion.Interfaces;

namespace GestorIncidencias.Aplicacion.Servicios;

public class AuthService
{
    private readonly IUsuarioRepository _usuarioRepository;
    private readonly ITokenService _tokenService;
    private readonly IPasswordHashService _passwordService;

    public AuthService(
        IUsuarioRepository usuarioRepository,
        ITokenService tokenService,
        IPasswordHashService passwordService)
    {
        _usuarioRepository = usuarioRepository;
        _tokenService = tokenService;
        _passwordService = passwordService;
    }

    public async Task<string?> IniciarSesionAsync(
        string correo,
        string password)
    {
        if (string.IsNullOrWhiteSpace(correo) ||
            string.IsNullOrWhiteSpace(password))
        {
            return null;
        }

        var usuario = await _usuarioRepository
            .ObtenerPorCorreoAsync(correo);

        if (usuario is null)
            return null;

        bool passwordValida = _passwordService
            .VerificarPassword(password, usuario.PasswordHash);

        if (!passwordValida)
            return null;

        return _tokenService.GenerarToken(
            usuario.Id,
            usuario.Correo);
    }
}
