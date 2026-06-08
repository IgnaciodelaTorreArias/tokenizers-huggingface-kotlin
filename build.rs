use std::io::Result;
fn main() -> Result<()> {
    prost_build::compile_protos(&["tokenizers_proto/protos/lib.proto"], &["tokenizers_proto/protos/"])?;
    #[cfg(target_os = "windows")]
    {
        let mut res = tauri_winres::WindowsResource::new();
        res.compile()?;
    }
    Ok(())
}
