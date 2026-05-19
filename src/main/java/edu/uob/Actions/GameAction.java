package edu.uob.Actions;

import java.util.Set;

public class GameAction
{
    private Set<String> triggers;
    private Set<String> subjects;
    private Set<String> consumed;
    private Set<String> produced;
    private String narration;

    public  GameAction(Set<String> triggers, Set<String> subjects, Set<String> consumed, Set<String> produced, String narration) {
        this.triggers = triggers;
        this.subjects = subjects;
        this.consumed = consumed;
        this.produced = produced;
        this.narration = narration;
    }
    public Set<String> getTriggers() {
        return triggers;
    }
    public Set<String> getSubjects() {
        return subjects;
    }
    public Set<String> getConsumed() {
        return consumed;
    }
    public Set<String> getProduced() {
        return produced;
    }
    public String getNarration() {
        return narration;
    }

}
