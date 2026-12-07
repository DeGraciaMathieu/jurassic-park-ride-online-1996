import java.applet.Applet;
import java.applet.AppletContext;
import java.applet.AudioClip;
import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.net.MalformedURLException;
import java.net.URL;
import java.util.Enumeration;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;

public class JPmazeFix extends JPmaze {
    private static final String ORIGINAL_HOST = "jurassic.unicity.com";

    static final String[] SOUNDS = {
        "audio/!wvoexit.au", "audio/!wvopowr.au", "audio/aeratamb.au", "audio/deatrex.au",
        "audio/elecprob.au", "audio/exstingu.au", "audio/handle.au", "audio/humamb.au",
        "audio/jp_p1.au", "audio/jp_p2.au", "audio/jp_p3.au", "audio/jpelev1.au",
        "audio/newsfire.au", "audio/rapcall.au", "audio/rapdead.au", "audio/rapgrowl.au",
        "audio/rapsupri.au", "audio/respirtr.au", "audio/robotarm.au", "audio/rrdeath1.au",
        "audio/scream.au", "audio/thud.au", "audio/wtrdrip.au", "audio/wtrrun3.au",
    };

    private final Map<String, AudioClip> sounds = new HashMap<>();

    // Le thread de jeu attend la fin du décompte par une boucle active sur repaint().
    // CheerpJ ordonnance les threads de façon coopérative : sans pause, l'affichage
    // ne tourne jamais et le décompte reste bloqué.
    public void repaint() {
        super.repaint();
        if (cycles > 0 && Thread.currentThread() == runner) {
            try { Thread.sleep(10); } catch (InterruptedException e) { }
        }
    }

    // Le jeu charge les sons d'ambiance des salles depuis paint(). Sous CheerpJ, une
    // attente réseau dans paint() bloque le navigateur : on précharge tous les sons
    // pendant le chargement initial, sur le thread de jeu.
    void load() {
        super.load();
        for (String sound : SOUNDS) {
            getAudioClip(getCodeBase(), sound);
        }
    }

    public AudioClip getAudioClip(URL base, String name) {
        AudioClip clip = sounds.get(name);
        if (clip == null) {
            clip = super.getAudioClip(base, name);
            sounds.put(name, clip);
        }
        return clip;
    }

    // Le menu du jeu ouvre des pages sur le serveur de 1996, disparu depuis.
    public AppletContext getAppletContext() {
        return new LocalizingContext(super.getAppletContext(), getDocumentBase());
    }

    // Le jeu vit dans jpmaze/ : la racine du site est le dossier parent.
    static URL localize(URL documentBase, URL target) {
        if (!ORIGINAL_HOST.equals(target.getHost())) {
            return target;
        }
        try {
            URL siteRoot = new URL(documentBase, "../");
            return new URL(siteRoot, target.getFile().substring(1));
        } catch (MalformedURLException e) {
            return target;
        }
    }

    private static class LocalizingContext implements AppletContext {
        private final AppletContext context;
        private final URL documentBase;

        LocalizingContext(AppletContext context, URL documentBase) {
            this.context = context;
            this.documentBase = documentBase;
        }

        public void showDocument(URL url) {
            context.showDocument(localize(documentBase, url));
        }

        public void showDocument(URL url, String target) {
            context.showDocument(localize(documentBase, url), target);
        }

        public AudioClip getAudioClip(URL url) { return context.getAudioClip(url); }
        public Image getImage(URL url) { return context.getImage(url); }
        public Applet getApplet(String name) { return context.getApplet(name); }
        public Enumeration<Applet> getApplets() { return context.getApplets(); }
        public void showStatus(String status) { context.showStatus(status); }
        public void setStream(String key, InputStream stream) throws IOException { context.setStream(key, stream); }
        public InputStream getStream(String key) { return context.getStream(key); }
        public Iterator<String> getStreamKeys() { return context.getStreamKeys(); }
    }
}
