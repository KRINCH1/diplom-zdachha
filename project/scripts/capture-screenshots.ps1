Add-Type -AssemblyName System.Windows.Forms
Add-Type -AssemblyName System.Drawing

function Wait-ForCondition {
    param(
        [scriptblock]$Condition,
        [int]$TimeoutMs = 15000
    )

    $sw = [System.Diagnostics.Stopwatch]::StartNew()
    while ($sw.ElapsedMilliseconds -lt $TimeoutMs) {
        [System.Windows.Forms.Application]::DoEvents()
        if (& $Condition) {
            return $true
        }
        Start-Sleep -Milliseconds 50
    }
    return $false
}

function Invoke-Eval {
    param(
        [System.Windows.Forms.WebBrowser]$Browser,
        [string]$Code
    )

    return $Browser.Document.InvokeScript("eval", @($Code))
}

function Save-ElementScreenshot {
    param(
        [string]$PagePath,
        [string]$Selector,
        [string]$OutputPath,
        [string]$PrepJs
    )

    $fullPagePath = [System.IO.Path]::GetFullPath($PagePath)
    $uri = [System.Uri]::new($fullPagePath)

    $form = New-Object System.Windows.Forms.Form
    $form.Width = 1600
    $form.Height = 1400
    $form.StartPosition = 'Manual'
    $form.Location = New-Object System.Drawing.Point(-32000, -32000)
    $form.ShowInTaskbar = $false
    $form.FormBorderStyle = 'None'

    $browser = New-Object System.Windows.Forms.WebBrowser
    $browser.Dock = 'Fill'
    $browser.ScrollBarsEnabled = $false
    $browser.ScriptErrorsSuppressed = $true
    $browser.WebBrowserShortcutsEnabled = $false
    $browser.AllowNavigation = $true

    $loaded = $false
    $browser.add_DocumentCompleted({
        if ($browser.ReadyState -eq [System.Windows.Forms.WebBrowserReadyState]::Complete) {
            $script:loaded = $true
        }
    })

    $form.Controls.Add($browser)
    $null = $form.Show()
    $browser.Navigate($uri)

    if (-not (Wait-ForCondition -Condition { $script:loaded } -TimeoutMs 20000)) {
        throw "Page did not load: $PagePath"
    }

    Start-Sleep -Milliseconds 500
    [System.Windows.Forms.Application]::DoEvents()

    if ($PrepJs) {
        $null = Invoke-Eval -Browser $browser -Code $PrepJs
        Start-Sleep -Milliseconds 250
        [System.Windows.Forms.Application]::DoEvents()
    }

    $rectJson = Invoke-Eval -Browser $browser -Code @"
(function() {
    function findEl(selector) {
        if (!selector) return null;
        if (selector.charAt(0) === "#") return document.getElementById(selector.substring(1));
        if (selector.charAt(0) === ".") return document.getElementsByClassName(selector.substring(1))[0];
        return document.getElementsByTagName(selector)[0];
    }
    var el = findEl("$Selector");
    if (!el) return null;
    var r = el.getBoundingClientRect();
    return JSON.stringify({
        x: Math.round(r.left + window.pageXOffset),
        y: Math.round(r.top + window.pageYOffset),
        width: Math.round(r.width),
        height: Math.round(r.height),
        pageWidth: Math.max(document.body.scrollWidth, document.documentElement.scrollWidth, r.width + 80),
        pageHeight: Math.max(document.body.scrollHeight, document.documentElement.scrollHeight, r.height + 80)
    });
})();
"@

    if (-not $rectJson) {
        throw "Selector not found: $Selector"
    }

    $rect = $rectJson | ConvertFrom-Json
    $captureWidth = [Math]::Min([int][Math]::Ceiling($rect.pageWidth + 40), 2400)
    $captureHeight = [Math]::Min([int][Math]::Ceiling($rect.pageHeight + 40), 2400)

    $form.Width = $captureWidth
    $form.Height = $captureHeight
    $browser.Width = $captureWidth
    $browser.Height = $captureHeight
    $form.Refresh()
    Start-Sleep -Milliseconds 250
    [System.Windows.Forms.Application]::DoEvents()

    $bitmap = New-Object System.Drawing.Bitmap($captureWidth, $captureHeight)
    $browser.DrawToBitmap($bitmap, [System.Drawing.Rectangle]::FromLTRB(0, 0, $captureWidth, $captureHeight))

    $pad = 12
    $cropX = [Math]::Max([int]$rect.x - $pad, 0)
    $cropY = [Math]::Max([int]$rect.y - $pad, 0)
    $cropWidth = [Math]::Min([int]$rect.width + ($pad * 2), $bitmap.Width - $cropX)
    $cropHeight = [Math]::Min([int]$rect.height + ($pad * 2), $bitmap.Height - $cropY)

    $cropRect = [System.Drawing.Rectangle]::FromLTRB(
        $cropX,
        $cropY,
        $cropX + $cropWidth,
        $cropY + $cropHeight
    )

    $cropped = $bitmap.Clone($cropRect, $bitmap.PixelFormat)
    [System.IO.Directory]::CreateDirectory([System.IO.Path]::GetDirectoryName($OutputPath)) | Out-Null
    $cropped.Save($OutputPath, [System.Drawing.Imaging.ImageFormat]::Png)

    $cropped.Dispose()
    $bitmap.Dispose()
    $form.Close()
    $form.Dispose()
}

$root = Split-Path -Parent $PSScriptRoot
$outDir = Join-Path $root "screenshots"

$jobs = @(
    @{
        Page = (Join-Path $root "index.html")
        Selector = ".content"
        Output = (Join-Path $outDir "main-page.png")
        PrepJs = @'
(function() {
    var el = document.getElementsByClassName("content")[0];
    if (!el) return;
    var clone = el.cloneNode(true);
    document.body.innerHTML = "";
    document.body.style.margin = "0";
    document.body.style.padding = "24px";
    document.body.style.background = "#ffffff";
    document.documentElement.style.background = "#ffffff";
    var wrap = document.createElement("div");
    wrap.style.display = "inline-block";
    wrap.style.maxWidth = "680px";
    wrap.appendChild(clone);
    document.body.appendChild(wrap);
})();
'@
    },
    @{
        Page = (Join-Path $root "articles.html")
        Selector = ".it-modal-card"
        Output = (Join-Path $outDir "books-page.png")
        PrepJs = @'
(function() {
    var modal = document.getElementById("addModal");
    var card = modal ? modal.getElementsByClassName("it-modal-card")[0] : null;
    if (!card) return;
    var clone = card.cloneNode(true);
    document.body.innerHTML = "";
    document.body.style.margin = "0";
    document.body.style.padding = "24px";
    document.body.style.background = "#ffffff";
    document.documentElement.style.background = "#ffffff";
    document.body.appendChild(clone);
})();
'@
    },
    @{
        Page = (Join-Path $root "java.html")
        Selector = "main"
        Output = (Join-Path $outDir "java-course.png")
        PrepJs = @'
(function() {
    var el = document.getElementsByTagName("main")[0];
    if (!el) return;
    var clone = el.cloneNode(true);
    document.body.innerHTML = "";
    document.body.style.margin = "0";
    document.body.style.padding = "24px";
    document.body.style.background = "#ffffff";
    document.documentElement.style.background = "#ffffff";
    var wrap = document.createElement("div");
    wrap.style.display = "inline-block";
    wrap.style.maxWidth = "980px";
    wrap.appendChild(clone);
    document.body.appendChild(wrap);
})();
'@
    },
    @{
        Page = (Join-Path $root "login.html")
        Selector = ".auth-panel"
        Output = (Join-Path $outDir "login.png")
        PrepJs = @'
(function() {
    var el = document.getElementsByClassName("auth-panel")[0];
    if (!el) return;
    var clone = el.cloneNode(true);
    document.body.innerHTML = "";
    document.body.style.margin = "0";
    document.body.style.padding = "24px";
    document.body.style.background = "#ffffff";
    document.documentElement.style.background = "#ffffff";
    document.body.appendChild(clone);
})();
'@
    },
    @{
        Page = (Join-Path $root "register.html")
        Selector = ".register-panel"
        Output = (Join-Path $outDir "register.png")
        PrepJs = @'
(function() {
    var el = document.getElementsByClassName("register-panel")[0];
    if (!el) return;
    var clone = el.cloneNode(true);
    document.body.innerHTML = "";
    document.body.style.margin = "0";
    document.body.style.padding = "24px";
    document.body.style.background = "#ffffff";
    document.documentElement.style.background = "#ffffff";
    document.body.appendChild(clone);
})();
'@
    }
)

foreach ($job in $jobs) {
    Save-ElementScreenshot -PagePath $job.Page -Selector $job.Selector -OutputPath $job.Output -PrepJs $job.PrepJs
    Write-Output $job.Output
}
