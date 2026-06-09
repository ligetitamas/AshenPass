package me.ltommi.ashenPass.utils.quest;

public class QuestDefinition {

    private final String id;

    private final QuestType type;
    private final String target;

    private final int requiredAmount;

    private final int xpReward;
    private final double moneyReward;

    public QuestDefinition(String id, QuestType type, String target, int requiredAmount, int xpReward, double moneyReward) {
        this.id = id;
        this.type = type;
        this.target = target;
        this.requiredAmount = requiredAmount;
        this.xpReward = xpReward;
        this.moneyReward = moneyReward;
    }

    public String getId() { return id; }
    public QuestType getType() { return type; }
    public String getTarget() { return target; }
    public int getRequiredAmount() { return requiredAmount; }
    public int getXpReward() { return xpReward; }
    public double getMoneyReward() { return moneyReward; }
}
