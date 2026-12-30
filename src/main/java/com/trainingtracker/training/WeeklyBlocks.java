package com.trainingtracker.training;

import java.util.List;
import java.util.Optional;

import com.trainingtracker.account.Accounts;
import com.trainingtracker.account.User;
import com.trainingtracker.catalog.Catalog;
import com.trainingtracker.domain.Modality;
import com.trainingtracker.domain.TargetProfile;
import com.trainingtracker.domain.Week;
import com.trainingtracker.domain.WeeklyBlock;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/** Each user's weeks and their targets. */
@Service
public class WeeklyBlocks {

	private final WeeklyBlockRepository blocks;

	private final Accounts accounts;

	private final Catalog catalog;

	WeeklyBlocks(WeeklyBlockRepository blocks, Accounts accounts, Catalog catalog) {
		this.blocks = blocks;
		this.accounts = accounts;
		this.catalog = catalog;
	}

	/** The user's block for a week. If it hasn't been stored yet, this is what it would start with. */
	@Transactional(readOnly = true)
	public WeeklyBlock look(User user, Week week) {
		List<Modality> modalities = catalog.modalities();
		return blocks.findByUserIdAndStartDate(user.id(), week.start())
			.map(stored -> stored.toDomain(modalities))
			.orElseGet(() -> startingBlock(user, week, modalities));
	}

	/** Stores the block for a week if it isn't stored yet, so that its targets are kept. */
	@Transactional
	public void keep(User user, Week week) {
		if (find(user, week).isEmpty()) {
			// Look again after waiting, in case another request has just stored it.
			accounts.takeTurn(user);
			if (find(user, week).isEmpty()) {
				store(user, startingBlock(user, week, catalog.modalities()));
			}
		}
	}

	/** Changes the profile of one week. Other stored weeks keep their targets. */
	@Transactional
	public void switchProfile(User user, Week week, String profileId) {
		TargetProfile profile = catalog.targetProfiles()
			.stream()
			.filter(candidate -> candidate.id().equals(profileId))
			.findFirst()
			.orElseThrow(UnknownProfileException::new);
		accounts.takeTurn(user);
		WeeklyBlock switched = look(user, week).switchTo(profile);
		find(user, week).ifPresentOrElse(stored -> stored.update(switched), () -> store(user, switched));
	}

	private Optional<WeeklyBlockEntity> find(User user, Week week) {
		return blocks.findByUserIdAndStartDate(user.id(), week.start());
	}

	private void store(User user, WeeklyBlock block) {
		blocks.save(new WeeklyBlockEntity(user.id(), block));
	}

	private WeeklyBlock startingBlock(User user, Week week, List<Modality> modalities) {
		List<WeeklyBlock> latestEarlier = blocks
			.findFirstByUserIdAndStartDateBeforeOrderByStartDateDesc(user.id(), week.start())
			.map(stored -> stored.toDomain(modalities))
			.stream()
			.toList();
		return WeeklyBlock.start(week, latestEarlier, catalog.defaultProfile());
	}

}
