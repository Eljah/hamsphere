#!/usr/bin/env bash
# A Maven compilation cannot detect a shader using reserved GLSL ES tokens.
set -euo pipefail
root=$(mktemp -d)
trap 'rm -rf "$root"' EXIT
{
  echo '<!doctype html><meta charset=utf-8><body>'
  for shader in assets/*.{vert,frag}; do
    printf '<script type="text/plain" id="%s">\n' "${shader##*/}"
    cat "$shader"; echo '</script>'
  done
  cat <<'HTML'
<script>
try {
 const gl=document.createElement("canvas").getContext("webgl");
 for(const [v,f] of [["scene.vert","scene.frag"],["scene.vert","depth.frag"],["shell.vert","shell.frag"],["silver.vert","silver.frag"],["hamster.vert","hamster.frag"],["globe.vert","globe.frag"],["scene.vert","reflection"]]){
   const p=gl.createProgram();
   for(const name of [v,f]){
     const s=gl.createShader(name===v?gl.VERTEX_SHADER:gl.FRAGMENT_SHADER);
     gl.shaderSource(s,name==='reflection'?'#define MIRROR_PASS\n'+document.getElementById('scene.frag').textContent:document.getElementById(name).textContent);gl.compileShader(s);
     if(!gl.getShaderParameter(s,gl.COMPILE_STATUS))throw Error(name+" "+gl.getShaderInfoLog(s));
     gl.attachShader(p,s);
   }
   gl.linkProgram(p);
   if(!gl.getProgramParameter(p,gl.LINK_STATUS))throw Error(gl.getProgramInfoLog(p));
 }
 document.body.textContent="Shader programs linked";
} catch(e) {document.body.textContent=e.message}
</script>
HTML
} >"$root/test.html"
"${CHROME:-google-chrome}" --headless --enable-unsafe-swiftshader --use-gl=angle --use-angle=swiftshader \
    --user-data-dir="$root/profile" --dump-dom "file://$root/test.html" >"$root/result"
cat "$root/result"
grep -q '<body>Shader programs linked' "$root/result"
