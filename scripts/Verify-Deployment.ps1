param(
    [Parameter(Mandatory = $true)]
    [uri]$SiteUrl,
    [string]$OutputPath = (Join-Path $PSScriptRoot '../evidence/https-check.json')
)
$ErrorActionPreference = 'Stop'
if ($SiteUrl.Scheme -ne 'https' -or -not $SiteUrl.IsDefaultPort -or $SiteUrl.UserInfo) {
    throw 'Укажите HTTPS-адрес сайта без логина, пароля и нестандартного порта.'
}
$origin = $SiteUrl.GetLeftPart([System.UriPartial]::Authority)
$siteHost = $SiteUrl.DnsSafeHost
$handler = [System.Net.Http.HttpClientHandler]::new()
$handler.AllowAutoRedirect = $false
$client = [System.Net.Http.HttpClient]::new($handler)
$client.Timeout = [TimeSpan]::FromSeconds(150)
$tcp = $null
$tls = $null
try {
    $httpResponse = $client.GetAsync("http://$siteHost/").GetAwaiter().GetResult()
    $target = $httpResponse.Headers.Location
    if ([int]$httpResponse.StatusCode -notin @(301,302,307,308) -or $null -eq $target -or
        $target.Scheme -ne 'https' -or $target.DnsSafeHost -ne $siteHost) {
        throw 'HTTP не перенаправляет на HTTPS того же сайта.'
    }
    $catalogResponse = $client.GetAsync("$origin/").GetAwaiter().GetResult()
    $html = $catalogResponse.Content.ReadAsStringAsync().GetAwaiter().GetResult()
    if ([int]$catalogResponse.StatusCode -ne 200 -or $html -notmatch 'FlowerShop') {
        throw 'Каталог FlowerShop не открылся с кодом 200.'
    }
    $healthResponse = $client.GetAsync("$origin/health").GetAwaiter().GetResult()
    $health = $healthResponse.Content.ReadAsStringAsync().GetAwaiter().GetResult() | ConvertFrom-Json
    if ([int]$healthResponse.StatusCode -ne 200 -or $health.status -ne 'UP') {
        throw 'Приложение или база данных не готовы.'
    }
    $tcp = [System.Net.Sockets.TcpClient]::new()
    $tcp.Connect($siteHost, 443)
    # Default platform validation checks the certificate chain and hostname.
    $tls = [System.Net.Security.SslStream]::new($tcp.GetStream(), $false)
    $tls.AuthenticateAsClient($siteHost)
    $certificate = [System.Security.Cryptography.X509Certificates.X509Certificate2]::new($tls.RemoteCertificate)
    $result = [ordered]@{
        checked_at_utc = [DateTime]::UtcNow.ToString('o')
        site_url = "$origin/"
        http_status = [int]$httpResponse.StatusCode
        redirect_location = $target.AbsoluteUri
        https_status = [int]$catalogResponse.StatusCode
        application_status = $health.status
        certificate_validated = $true
        certificate_subject = $certificate.Subject
        certificate_issuer = $certificate.Issuer
        certificate_not_before_utc = $certificate.NotBefore.ToUniversalTime().ToString('o')
        certificate_not_after_utc = $certificate.NotAfter.ToUniversalTime().ToString('o')
        certificate_sha256 = $certificate.GetCertHashString([System.Security.Cryptography.HashAlgorithmName]::SHA256)
        tls_protocol = $tls.SslProtocol.ToString()
    }
    $outputFile = [IO.Path]::GetFullPath($OutputPath)
    [IO.Directory]::CreateDirectory([IO.Path]::GetDirectoryName($outputFile)) | Out-Null
    $result | ConvertTo-Json | Set-Content -LiteralPath $outputFile -Encoding utf8
    Write-Output "HTTPS, сертификат и FlowerShop проверены. Результат: $outputFile"
} finally {
    if ($tls) { $tls.Dispose() }
    if ($tcp) { $tcp.Dispose() }
    $client.Dispose()
    $handler.Dispose()
}
