package libtrack.ui;

/** A screen that can rebuild its contents from the database when it becomes visible. */
public interface Refreshable {
    void refresh();
}
