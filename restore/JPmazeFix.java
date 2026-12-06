// Le thread de jeu attend la fin du décompte par une boucle active sur repaint().
// CheerpJ ordonnance les threads de façon coopérative : sans pause, l'affichage
// ne tourne jamais et le décompte reste bloqué.
public class JPmazeFix extends JPmaze {
    public void repaint() {
        super.repaint();
        if (cycles > 0 && Thread.currentThread() == runner) {
            try { Thread.sleep(10); } catch (InterruptedException e) { }
        }
    }
}
