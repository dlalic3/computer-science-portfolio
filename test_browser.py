"""Optional browser smoke test: pip install playwright; playwright install chromium.
Set CHROMIUM_PATH if using a system Chromium executable."""
from pathlib import Path
from playwright.sync_api import sync_playwright
import threading, http.server, functools, os
class Quiet(http.server.SimpleHTTPRequestHandler):
    def log_message(self,*args): pass
root=Path(__file__).resolve().parent
server=http.server.ThreadingHTTPServer(("127.0.0.1",0),functools.partial(Quiet,directory=str(root)))
threading.Thread(target=server.serve_forever,daemon=True).start()
try:
    with sync_playwright() as p:
        options={"headless":True}
        if os.getenv("CHROMIUM_PATH"): options["executable_path"]=os.environ["CHROMIUM_PATH"]
        browser=p.chromium.launch(**options)
        page=browser.new_page(viewport={"width":1280,"height":900},device_scale_factor=1)
        errors=[]
        page.on("pageerror",lambda e:errors.append(str(e)))
        url=f"http://127.0.0.1:{server.server_port}/"
        page.goto(url,wait_until="networkidle")
        if os.getenv("SAVE_PREVIEW"):page.screenshot(path=str(root/"preview.png"),full_page=True)
        assert page.locator("#rows tr").count()==5
        page.get_by_role("button",name="New project").click()
        page.get_by_label("Project name").fill("Test repaint")
        page.get_by_label("Client name").fill("Test client")
        page.locator("#status").select_option("Active")
        page.get_by_label("Due date").fill("2027-03-04")
        page.get_by_label("Budget ($)").fill("123.45")
        page.get_by_role("button",name="Save project").click()
        assert page.locator("#rows tr").count()==6
        page.get_by_label("Search projects").fill("Test repaint")
        assert page.locator("#rows tr").count()==1
        page.get_by_label("Edit Test repaint").click()
        page.locator("#status").select_option("Completed")
        page.get_by_role("button",name="Save project").click()
        assert "Completed" in page.locator("#rows tr").inner_text()
        page.reload(wait_until="networkidle")
        assert page.locator("#rows tr").count()==6
        page.once("dialog",lambda d:d.accept())
        page.get_by_label("Delete Test repaint").click()
        assert page.locator("#rows tr").count()==5
        page.set_viewport_size({"width":390,"height":844})
        assert page.evaluate("document.documentElement.scrollWidth === innerWidth"),"page overflow"
        if os.getenv("SAVE_PREVIEW"):page.screenshot(path=str(root/"preview-mobile.png"),full_page=True)
        assert not errors,errors
        browser.close()
        print("PASS browser create, filter, edit, persistence, delete, mobile layout and no JavaScript errors")
finally:server.shutdown()
